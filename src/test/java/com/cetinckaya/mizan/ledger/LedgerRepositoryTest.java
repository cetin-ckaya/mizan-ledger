package com.cetinckaya.mizan.ledger;

import com.cetinckaya.mizan.TestcontainersConfiguration;
import com.cetinckaya.mizan.account.Account;
import com.cetinckaya.mizan.account.AccountRepository;
import com.cetinckaya.mizan.account.AccountStatus;
import com.cetinckaya.mizan.account.AccountType;
import com.cetinckaya.mizan.common.Currency;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration.class)
public class LedgerRepositoryTest {

    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JournalEntryRepository journalEntryRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private LedgerLineRepository ledgerLineRepository;

    @Test
    void savesEntryWithBalancedLines(){

        Account account = new Account(
                "TR330006100519786457841326",
                1L,
                Currency.TRY,
                AccountType.VADESIZ,
                AccountStatus.ACTIVE
        );

        Account account2 = new Account(
                "TR330006100519786457841346",
                1L,
                Currency.TRY,
                AccountType.VADESIZ,
                AccountStatus.ACTIVE
        );

        Account saved = accountRepository.save(account);
        Account saved2 = accountRepository.save(account2);

        JournalEntry journalEntry = new JournalEntry(
                "TEST-001",
                TransferType.HAVALE,
                "Test",
                LocalDate.now(),
                LocalDate.now(),
                null,
                null
        );

        JournalEntry savedJournalEntry = journalEntryRepository.save(journalEntry);

        LedgerLine ledgerLine = new LedgerLine(
                journalEntry,
                saved.getId(),
                Direction.D,
                new BigDecimal("250"),
                Currency.TRY
        );

        LedgerLine ledgerLine2 = new LedgerLine(
                journalEntry,
                saved2.getId(),
                Direction.C,
                new BigDecimal("250"),
                Currency.TRY
        );

        LedgerLine savedLedgerLine = ledgerLineRepository.save(ledgerLine);
        LedgerLine savedLedgerLine2 = ledgerLineRepository.save(ledgerLine2);

        entityManager.flush();
        entityManager.clear();

        /*
         Sadece bu testin oluşturduğu kayda ait satırları oku.
         findAll() tablodaki HER satırı getirirdi; tabloda başka transferler varsa
         size() 2 olmaz ve test boşuna kırmızı yanardı.
         savedJournalEntry.getId(): save() sırasında sequence'ten alınan entry_id.
         */
        List<LedgerLine> lines = ledgerLineRepository.findByEntryId(savedJournalEntry.getId());

        assertEquals(2, lines.size());

        BigDecimal debitTotal =  BigDecimal.ZERO;
        BigDecimal creditTotal =  BigDecimal.ZERO;

        for (LedgerLine line : lines) {
            if (line.getDirection() == Direction.D) {
                debitTotal = debitTotal.add(line.getAmount());
            }
            else if (line.getDirection() == Direction.C) {
                creditTotal = creditTotal.add(line.getAmount());
            }
        }

        /*
            ilk değer beklediğimiz değer ikinci değer çalıştırma sonucu dönen değer.
            D toplamı = C toplamı mı? (compareTo sonucu 0 ise eşit)
            * */
        assertEquals(0, debitTotal.compareTo(creditTotal));

        assertEquals(0, debitTotal.compareTo(new  BigDecimal("250")));

    }

}
