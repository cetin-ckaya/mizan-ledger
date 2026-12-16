package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.TestcontainersConfiguration;
import com.cetinckaya.mizan.account.AccountResponse;
import com.cetinckaya.mizan.account.AccountService;
import com.cetinckaya.mizan.account.AccountType;
import com.cetinckaya.mizan.account.CreateAccountRequest;
import com.cetinckaya.mizan.common.Currency;
import com.cetinckaya.mizan.ledger.LedgerLineRepository;
import com.cetinckaya.mizan.ledger.LedgerService;
import com.cetinckaya.mizan.ledger.TransferType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional          //test bitince her şeyi rollbackleyen anotasyon bu sayede db de iz bırakılmaz
@Import(TestcontainersConfiguration.class)
public class RandomTransferTest {
    private static final int ACCOUNT_COUNT = 10;
    private static final int TRANSFER_COUNT = 1000;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private LedgerLineRepository  ledgerLineRepository;




    @Test
    void randomTransferKeepLedgerBalanced(){
        Random random = new Random(42);

        List<AccountResponse> accounts = new ArrayList<>();

        //10 hesap + her birine NAKIT 1000
        for (int i = 0; i < ACCOUNT_COUNT; i++) {
            AccountResponse account = accountService.createAccount(new CreateAccountRequest(
                    "TRRANDOM" +i,
                    1L,
                    Currency.TRY,
                    AccountType.VADESIZ));
            accounts.add(account);

            transferService.transfer(new TransferRequest(
                    "MZN-KASA-TRY",
                    account.iban(),
                    new BigDecimal("1000"),
                    TransferType.NAKIT,
                    null,
                    UUID.randomUUID().toString()
            ));
        }

        int accepted = 0;
        int rejected = 0;

        //1000 rastgele havale
        for (int i = 0; i < TRANSFER_COUNT; i++) {
            AccountResponse source = accounts.get(random.nextInt(ACCOUNT_COUNT)); // 0-9 arası indexli rastgele hesabı seçiyor kaynak hesap olarak

            AccountResponse target = accounts.get(random.nextInt(ACCOUNT_COUNT));
            while (target.id().equals(source.id())) { //aynı hesap olmasın
                target = accounts.get(random.nextInt(ACCOUNT_COUNT));
            }

            // 1 ile 49.999 arası tam sayı, 2 ondalık basamakla: 0,01 – 499,99 TL (kuruşlu tutarlar da test edilsin)
            BigDecimal amount = BigDecimal.valueOf(random.nextInt(1, 50_000), 2);

            try {
                transferService.transfer(new TransferRequest(
                        source.iban(),
                        target.iban(),
                        amount,
                        TransferType.HAVALE,
                        null,
                        UUID.randomUUID().toString()
                ));
                accepted++;
            }catch (IllegalStateException e){
                rejected++;
            }
        }
        System.out.println("Accepted: " + accepted + " Rejected: " + rejected);

        //Bütün defter: ledgerImbalance() sıfır mı?
        assertEquals(0, ledgerLineRepository.ledgerImbalance().compareTo(BigDecimal.ZERO));

        //Dengesiz fiş sayısı 0 mı?
        assertEquals(0L, ledgerLineRepository.countUnbalancedEntries());



        //hesap bakiyeleri 0 a veya daha düşüğe düştü mü diye kontrol sağlar
        for (AccountResponse account : accounts) {
            BigDecimal balance = ledgerService.getBalance(account.id());
            assertTrue(balance.compareTo(BigDecimal.ZERO) >= 0);
        }

        //HAVALE parayı sadece bu 10 hesap ARASINDA taşır.
        // 10 hesabın bakiyelerinin toplamı = 10 × 1000 = 10000 olmalı.
        BigDecimal total = BigDecimal.ZERO;
        for (AccountResponse account : accounts) {
            total = total.add(ledgerService.getBalance(account.id()));
        }
        assertEquals(0, total.compareTo(new BigDecimal("10000")));
    }
}

