package com.cetinckaya.mizan.ledger;

import com.cetinckaya.mizan.common.Currency;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LedgerService {
    private final JournalEntryRepository journalEntryRepository;
    private final LedgerLineRepository ledgerLineRepository;


    public LedgerService(JournalEntryRepository journalEntryRepository, LedgerLineRepository ledgerLineRepository) {
        this.journalEntryRepository = journalEntryRepository;
        this.ledgerLineRepository = ledgerLineRepository;
    }

    @Transactional
    public PostedEntry postTransfer(Long sourceAccountId, Long targetAccountId, BigDecimal amount, Currency currency,
                                    TransferType transferType, String description, String idempotencyKey) {

        String refNo = journalEntryRepository.nextReferenceNo();

        LocalDate bookingDate = LocalDate.now();
        LocalDate valueDate = bookingDate;

        JournalEntry journalEntry = new JournalEntry(
                refNo,
                transferType,
                description,
                bookingDate,
                valueDate,
                idempotencyKey,
                null
        );

        JournalEntry savedEntry = journalEntryRepository.save(journalEntry);

        LedgerLine sourceLine = new LedgerLine(
                savedEntry,
                sourceAccountId,
                Direction.D,
                amount,
                currency
        );

        LedgerLine targetLine = new LedgerLine(
                savedEntry,
                targetAccountId,
                Direction.C,
                amount,
                currency
        );

        ledgerLineRepository.save(sourceLine);
        ledgerLineRepository.save(targetLine);

        return new PostedEntry(
                savedEntry.getId(),
                refNo,
                bookingDate,
                valueDate
        );

    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long accountId) {
        return ledgerLineRepository.balanceOf(accountId);
    }

    @Transactional(readOnly = true)
    public Optional<RecordedTransfer> findByIdempotencyKey(String idempotencyKey) {
        Optional<JournalEntry> found = journalEntryRepository.findByIdempotencyKey(idempotencyKey);

        if (found.isEmpty()) {
            return Optional.empty();
        }

        JournalEntry entry = found.get(); //neden get kullandık ne işimize yaradı.

        List<LedgerLine> lines = ledgerLineRepository.findByEntryId(entry.getId()); //fonksitonun içindeki entry.getıd yukarda tanımladıgımız entrynin id sinden geldi di mi

        LedgerLine debit = null;
        LedgerLine credit = null;
        for (LedgerLine line : lines) {
            if (line.getDirection() == Direction.D) {
                debit = line;
            } else {
                credit = line;
            }
        }

        return Optional.of(new RecordedTransfer(
                entry.getId(),
                entry.getReferenceNo(),
                entry.getTransferType(),
                debit.getAccountId(),
                credit.getAccountId(),
                debit.getAmount(),
                entry.getBookingDate(),
                entry.getValueDate()

        ));
    }

    @Transactional(readOnly = true)
    public List<StatementLine> getStatement(Long accountId) {
        return ledgerLineRepository.statementOf(accountId);
    }


}
