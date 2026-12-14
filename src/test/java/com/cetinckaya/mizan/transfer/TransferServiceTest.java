package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.TestcontainersConfiguration;
import com.cetinckaya.mizan.account.*;
import com.cetinckaya.mizan.common.Currency;
import com.cetinckaya.mizan.ledger.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration.class)
public class TransferServiceTest {
    @Autowired
    private TransferService transferService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private LedgerLineRepository ledgerLineRepository;

    @Autowired
    private EntityManager entityManager;
    @Autowired
    private LedgerService ledgerService;

    @Test
    void transferWriteBalancedEntry() {
        AccountResponse account = accountService.createAccount(new CreateAccountRequest(
                "TR45684521",
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        AccountResponse account2 = accountService.createAccount(new CreateAccountRequest(
                "TR45684456521",
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        transferService.transfer(new TransferRequest(
                "MZN-KASA-TRY",
                "TR45684521",
                new BigDecimal("1000"),
                TransferType.NAKIT,
                null,
                UUID.randomUUID().toString()
        ));

        TransferResponse response = transferService.transfer(new TransferRequest(
                "TR45684521",
                "TR45684456521",
                new BigDecimal("300"),
                TransferType.HAVALE,
                null,
                UUID.randomUUID().toString()
        ));

        /*
         flush: Hibernate'in beklettiği INSERT'leri (write-behind) şimdi Oracle'a gönderir.
         clear: Hibernate'in bellekteki kopyalarını (persistence context) siler.
         İkisi olmadan aşağıdaki okuma veritabanına değil belleğe gider ve test
         "Oracle'a gerçekten yazıldı mı?" sorusunu cevaplamaz. Transaction açık kalır,
         test bitince @Transactional her şeyi rollback eder; DB'de iz kalmaz.
         */
        entityManager.flush();
        entityManager.clear();

        /*
         Bu transfere ait satırları Oracle'dan oku: where entry_id = ?
         findAll() değil, çünkü tabloda başka transferlerin satırları da olabilir.
         */
        List<LedgerLine> lines = ledgerLineRepository.findByEntryId(response.entryId());

        // Bir transfer = tam iki satır (bir D, bir C). Fazlası veya eksiği hata.
        assertEquals(2, lines.size());

        /*
         Referans numarası Oracle'daki native sorgudan geldi mi?
         Format: 'MZN' + YYYYMMDD + 9 haneli sequence. startsWith true/false döner,
         assertTrue tek bir boolean bekler.
         */
        assertTrue(response.referenceNo().startsWith("MZN"));

        /*
         D ve C toplamlarını ayrı ayrı topla.
         BigDecimal immutable: add() yeni nesne döner, sonucu geri atamak şart.
         */
        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;

        for (LedgerLine line : lines) {
            if (line.getDirection() == Direction.D) {
                debitTotal = debitTotal.add(line.getAmount());
            } else if (line.getDirection() == Direction.C) {
                creditTotal = creditTotal.add(line.getAmount());
            }
        }


        assertEquals(0, ledgerService.getBalance(account.id()).compareTo(new BigDecimal("700")));


        /*
            ilk değer beklediğimiz değer ikinci değer çalıştırma sonucu dönen değer.
            D toplamı = C toplamı mı? (compareTo sonucu 0 ise eşit)
            * */
        assertEquals(0, debitTotal.compareTo(creditTotal));

        /*
         Toplamlar eşit ama doğru tutarda mı? İstenen 300 deftere 300 olarak yazılmalı.
         (LedgerService'te sabit 250 kalsaydı bu satır yakalardı.)
         equals değil compareTo: Oracle'dan 300.0000 gelir, equals ölçeği de karşılaştırır.
         */
        assertEquals(0, debitTotal.compareTo(new BigDecimal("300")));


    }

    @Test
    void sameIdempotencyKeyCreatesOneTransfer(){
        AccountResponse account = accountService.createAccount(new CreateAccountRequest(
                "TR2345684521",
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        AccountResponse account2 = accountService.createAccount(new CreateAccountRequest(
                "TR12345684521",
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        transferService.transfer(new TransferRequest(
                "MZN-KASA-TRY",
                "TR2345684521",
                new BigDecimal("1000"),
                TransferType.NAKIT,
                null,
                UUID.randomUUID().toString()
        ));

        String key = UUID.randomUUID().toString();



        TransferResponse first = transferService.transfer(new TransferRequest(
                "TR2345684521",
                "TR12345684521",
                new BigDecimal("100"),
                TransferType.HAVALE,
                null,
                key
        ));

        for (int i = 0; i < 9; i++) {
            TransferResponse again = transferService.transfer(new TransferRequest(
                    "TR2345684521",
                    "TR12345684521",
                    new BigDecimal("100"),
                    TransferType.HAVALE,
                    null,
                    key
            ));
            assertEquals(first.entryId(), again.entryId());
        }

        //Para sadece BİR kez gitmiş olmalı.
        assertEquals(0, ledgerService.getBalance(account.id()).compareTo(new BigDecimal("900")));

        assertEquals(0,ledgerService.getBalance(account2.id()).compareTo(new BigDecimal("100")));
    }

    @Test
    void sameKeyWithDifferentRequestIsRejected(){
        AccountResponse account = accountService.createAccount(new CreateAccountRequest(
                "TR32345684521",
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        AccountResponse account2 = accountService.createAccount(new CreateAccountRequest(
                "TR212345684521",
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        transferService.transfer(new TransferRequest(
                "MZN-KASA-TRY",
                "TR32345684521",
                new BigDecimal("1000"),
                TransferType.NAKIT,
                null,
                UUID.randomUUID().toString()
        ));

        String key = UUID.randomUUID().toString();

        TransferResponse first = transferService.transfer(new TransferRequest(
                "TR32345684521",
                "TR212345684521",
                new BigDecimal("100"),
                TransferType.HAVALE,
                null,
                key
        ));

        /*
         Aynı key, FARKLI tutar (500): key başka bir niyete tekrar kullanılıyor.
         TransferService içerik karşılaştırmasında sameRequest=false bulur ve
         IllegalStateException fırlatır (API'de 409). assertThrows bunu bekler;
         exception gelmezse test kırmızı olur.
         Lambda (() -> ...) şart: çağrıyı assertThrows kendisi çalıştırıp exception'ı yakalasın.
         */
        assertThrows(IllegalStateException.class, () -> transferService.transfer(new TransferRequest(
                "TR32345684521",
                "TR212345684521",
                new BigDecimal("500"),         // farklı tutar
                TransferType.HAVALE,
                null,
                key                            // aynı key
        )));

        // Para sadece ilk (100 TL'lik) istek kadar gitmiş olmalı: 1000 - 100 = 900.
        assertEquals(0, ledgerService.getBalance(account.id()).compareTo(new BigDecimal("900")));
        assertEquals(0, ledgerService.getBalance(account2.id()).compareTo(new BigDecimal("100")));
    }
}
