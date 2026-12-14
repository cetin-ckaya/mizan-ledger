package com.cetinckaya.mizan.ledger;

import com.cetinckaya.mizan.TestcontainersConfiguration;
import com.cetinckaya.mizan.account.Account;
import com.cetinckaya.mizan.account.AccountRepository;
import com.cetinckaya.mizan.account.AccountStatus;
import com.cetinckaya.mizan.account.AccountType;
import com.cetinckaya.mizan.common.Currency;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class LedgerServiceTest {
    @Autowired
    private LedgerService ledgerService;
    @Autowired
    private JournalEntryRepository journalEntryRepository;
    @Autowired
    private LedgerLineRepository ledgerLineRepository;
    @Autowired
    private AccountRepository accountRepository;

    @Test
    void failedPostingLeavesNoTrace(){

        Account account = new Account(
                "TR" + System.currentTimeMillis(),
                1L,
                Currency.TRY,
                AccountType.VADESIZ,
                AccountStatus.ACTIVE
        );

        Account source = accountRepository.save(account);

        long entriesBefore = journalEntryRepository.count();
        long linesBefore = ledgerLineRepository.count();

        assertThrows(DataIntegrityViolationException.class, () -> ledgerService.postTransfer(
                source.getId(),
                99999999L,
                new BigDecimal("250"),
                source.getCurrency(),
                TransferType.HAVALE,
                null,
                null
        ));

        assertEquals(entriesBefore, journalEntryRepository.count());
        assertEquals(linesBefore, ledgerLineRepository.count());

    }
}
