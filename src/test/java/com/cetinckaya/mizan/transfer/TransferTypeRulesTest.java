package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.TestcontainersConfiguration;
import com.cetinckaya.mizan.account.AccountResponse;
import com.cetinckaya.mizan.account.AccountService;
import com.cetinckaya.mizan.account.AccountType;
import com.cetinckaya.mizan.account.CreateAccountRequest;
import com.cetinckaya.mizan.common.Currency;
import com.cetinckaya.mizan.ledger.LedgerService;
import com.cetinckaya.mizan.ledger.TransferType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration.class)
public class TransferTypeRulesTest {

    // TransferService'teki EFT mesajının birebir kopyası. İki ret testi de kullanıyor;
    // mesaj bir yerde değişirse tek yerden güncellenir.
    private static final String EFT_CLOSED_MESSAGE =
            "EFT is only available on weekdays between 08:30 and 17:30 (Europe/Istanbul)";

    @Autowired
    private  AccountService accountService;
    @Autowired
    private  LedgerService ledgerService;
    @Autowired
    private JdbcTemplate jdbcTemplate;



    private TransferService serviceAt(LocalDateTime dateTime) {
        Clock clock  = Clock.fixed(dateTime.atZone(ZoneId.of("Europe/Istanbul")).toInstant(), ZoneId.of("Europe/Istanbul"));

        return new  TransferService(accountService, ledgerService, clock);
    }

    private AccountResponse openAccountWithBalance(String iban, BigDecimal amount) {
        AccountResponse account = accountService.createAccount(new CreateAccountRequest(
                iban,
                1L,
                Currency.TRY,
                AccountType.VADESIZ
                ));

        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            serviceAt(LocalDateTime.of(2026,12,15,10,30)).transfer(new TransferRequest(
                    "MZN-KASA-TRY",
                    iban,
                    amount,
                    TransferType.NAKIT,
                    null,
                    UUID.randomUUID().toString()
            ));
        }

        return account;
    }

    @Test
    void eftOnWeekdayWithinHoursIsAccepted(){
        AccountResponse source = openAccountWithBalance("TRTEST1",new BigDecimal("1000"));
        AccountResponse target = openAccountWithBalance("TRTEST2",new BigDecimal("0"));

        // 15 Aralık 2026 SALI, 10:30 (19 Aralık cumartesiydi; düzeltildi)
        serviceAt(LocalDateTime.of(2026,12,15,10,30)).transfer(new TransferRequest(
                source.iban(),
                target.iban(),
                new BigDecimal("100"),
                TransferType.EFT,
                null,
                UUID.randomUUID().toString()
        ));

        assertEquals(0, ledgerService.getBalance(source.id()).compareTo(new BigDecimal("900")));
        assertEquals(0, ledgerService.getBalance(target.id()).compareTo(new BigDecimal("100")));
    }

    /*
     Saat mesai içinde (10:30) ama gün cumartesi → reddedilmeli.
     Mesaj da kontrol ediliyor: IllegalStateException başka kurallardan da gelebilir (Gün 29).
     Reddedilen transfer iz bırakmamalı: kaynak hâlâ 1000.
     */
    @Test
    void eftOnWeekendIsRejected() {
        AccountResponse source = openAccountWithBalance("TRTEST3", new BigDecimal("1000"));
        AccountResponse target = openAccountWithBalance("TRTEST4", BigDecimal.ZERO);

        // 19 Aralık 2026 CUMARTESİ, 10:30
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> serviceAt(LocalDateTime.of(2026, 12, 19, 10, 30)).transfer(new TransferRequest(
                        source.iban(),
                        target.iban(),
                        new BigDecimal("100"),
                        TransferType.EFT,
                        null,
                        UUID.randomUUID().toString()
                )));

        assertEquals(EFT_CLOSED_MESSAGE, exception.getMessage());
        assertEquals(0, ledgerService.getBalance(source.id()).compareTo(new BigDecimal("1000")));
    }

    /*
     Sınır değer (açılış): kural "!time.isBefore(08:30)" → 08:30'un kendisi DAHİL.
     Biri kuralı "time.isAfter(08:30)" yaparsa 08:30 reddedilir ve bu test kırmızı olur.
     */
    @Test
    void eftAtOpeningTimeIsAccepted() {
        AccountResponse source = openAccountWithBalance("TRTEST5", new BigDecimal("1000"));
        AccountResponse target = openAccountWithBalance("TRTEST6", BigDecimal.ZERO);

        // SALI, tam 08:30
        serviceAt(LocalDateTime.of(2026, 12, 15, 8, 30)).transfer(new TransferRequest(
                source.iban(),
                target.iban(),
                new BigDecimal("100"),
                TransferType.EFT,
                null,
                UUID.randomUUID().toString()
        ));

        assertEquals(0, ledgerService.getBalance(target.id()).compareTo(new BigDecimal("100")));
    }

    /*
     Sınır değer (kapanış): aralık yarı açık [08:30, 17:30) → 17:30'un kendisi HARİÇ.
     Kural "time.isBefore(17:30)": 17:30, 17:30'dan önce değil → reddedilir.
     Bu test "kapanış saati dahil değil" kararını kodda belgeliyor.
     */
    @Test
    void eftAtClosingTimeIsRejected() {
        AccountResponse source = openAccountWithBalance("TRTEST7", new BigDecimal("1000"));
        AccountResponse target = openAccountWithBalance("TRTEST8", BigDecimal.ZERO);

        // SALI, tam 17:30
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> serviceAt(LocalDateTime.of(2026, 12, 15, 17, 30)).transfer(new TransferRequest(
                        source.iban(),
                        target.iban(),
                        new BigDecimal("100"),
                        TransferType.EFT,
                        null,
                        UUID.randomUUID().toString()
                )));

        assertEquals(EFT_CLOSED_MESSAGE, exception.getMessage());
        assertEquals(0, ledgerService.getBalance(source.id()).compareTo(new BigDecimal("1000")));
    }

    @Test
    void fastAtLimitIsAccepted(){
        AccountResponse source = openAccountWithBalance("TRTESTTT1231", new BigDecimal("300000"));
        AccountResponse target  = openAccountWithBalance("TRTESTTT123123123232", new BigDecimal("0"));

        serviceAt(LocalDateTime.of(2026,12,15,10,30)).transfer(new TransferRequest(
                source.iban(),
                target.iban(),
                new BigDecimal("300000"),
                TransferType.FAST,
                null,
                UUID.randomUUID().toString()
        ));

        assertEquals(0, ledgerService.getBalance(target.id()).compareTo(new BigDecimal("300000")));
    }

    @Test
    void fastAboveLimitIsRejected(){
        AccountResponse source = openAccountWithBalance("TRTESTTT1222231", new BigDecimal("300000"));
        AccountResponse target  = openAccountWithBalance("TRTESTTT123133323123232", new BigDecimal("0"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> serviceAt(LocalDateTime.of(2026,12,15,10,30)).transfer(new TransferRequest(
                source.iban(),
                target.iban(),
                new BigDecimal("300000.01"),
                TransferType.FAST,
                null,
                UUID.randomUUID().toString()
        )));

        assertEquals("FAST amount must not exceed 300000 TRY",exception.getMessage());
        assertEquals(0, ledgerService.getBalance(source.id()).compareTo(new BigDecimal("300000")));

    }

    private void setTransferLimit(Long accountId, String transferType, BigDecimal maxAmount){
        jdbcTemplate.update("INSERT INTO account_limit (account_id, transfer_type, max_amount) VALUES (?, ?, ?)", accountId, transferType, maxAmount);
    }

    //kullanıcıya koyduğunuz hesap limiitinin üstünde bir transfer yapılırsa para gidiyor mu testi
    @Test
    void transferAboveAccountLimitIsRejected(){
        AccountResponse source = openAccountWithBalance("TRTESTA112",new BigDecimal("1000"));
        AccountResponse target = openAccountWithBalance("TRTESTB112",new BigDecimal("0"));

        setTransferLimit(source.id(),"HAVALE",new BigDecimal("500"));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> serviceAt(LocalDateTime.of(2026,12,15,10,30)).transfer(new TransferRequest(
                source.iban(),
                target.iban(),
                new BigDecimal("501"),
                TransferType.HAVALE,
                null,
                UUID.randomUUID().toString()
        )));

        assertEquals("Amount exceeds the account's HAVALE limit of 500 TRY",exception.getMessage());
        assertEquals(0, ledgerService.getBalance(source.id()).compareTo(new BigDecimal("1000")));
    }

    //tam limiti transfer ederse geçiyor mu testi
    @Test
    void transferAtAccountLimitIsAccepted(){
        AccountResponse source = openAccountWithBalance("TRTESTAA112", new BigDecimal("1000"));
        AccountResponse target = openAccountWithBalance("TRTESTBB12", new BigDecimal("0"));

        setTransferLimit(source.id(),"HAVALE",new BigDecimal("500"));

        serviceAt(LocalDateTime.of(2026,12,15,10,30)).transfer(new TransferRequest(
                source.iban(),
                target.iban(),
                new BigDecimal("500"),
                TransferType.HAVALE,
                null,
                UUID.randomUUID().toString()
        ));

        assertEquals(0, ledgerService.getBalance(target.id()).compareTo(new BigDecimal("500")));
    }


}
