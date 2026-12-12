package com.cetinckaya.mizan.ledger;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordedTransfer(
        Long entryId,
        String referenceNo,
        TransferType transferType,
        Long sourceAccountId,
        Long targetAccountId,
        BigDecimal amount,
        LocalDate bookingDate,
        LocalDate valueDate
) {
}
