package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.account.AccountService;
import com.cetinckaya.mizan.account.AccountType;
import com.cetinckaya.mizan.account.CreateAccountRequest;
import com.cetinckaya.mizan.common.Currency;
import com.cetinckaya.mizan.ledger.Direction;
import com.cetinckaya.mizan.ledger.LedgerLine;
import com.cetinckaya.mizan.ledger.LedgerLineRepository;
import com.cetinckaya.mizan.ledger.TransferType;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
public class TransferServiceTest {
    @Autowired
    private TransferService transferService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private LedgerLineRepository ledgerLineRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void transferWriteBalancedEntry() {
        accountService.createAccount(new CreateAccountRequest(
                "TR45684521",
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        accountService.createAccount(new CreateAccountRequest(
                "TR45684456521",
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        TransferResponse response = transferService.transfer(new TransferRequest(
                "TR45684521",
                "TR45684456521",
                new BigDecimal("300"),
                TransferType.HAVALE,
                null,
                null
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
}
