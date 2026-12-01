package com.cetinckaya.mizan.ledger;

import org.springframework.stereotype.Service;

@Service
public class LedgerService {
    private final JournalEntryRepository journalEntryRepository;
    private final LedgerLineRepository ledgerLineRepository;


    public LedgerService(JournalEntryRepository journalEntryRepository, LedgerLineRepository ledgerLineRepository) {
        this.journalEntryRepository = journalEntryRepository;
        this.ledgerLineRepository = ledgerLineRepository;
    }


}
