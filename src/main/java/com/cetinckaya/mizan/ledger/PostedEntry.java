package com.cetinckaya.mizan.ledger;

import java.time.LocalDate;

public record PostedEntry(
        Long entryId,
        String referenceNo,
        LocalDate bookingDate,
        LocalDate valueDate
) {
}
