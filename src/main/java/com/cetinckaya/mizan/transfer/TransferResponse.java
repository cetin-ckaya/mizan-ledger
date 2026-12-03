package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.ledger.TransferType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransferResponse (
        Long entryId,
        String referenceNo,
        String sourceIban,
        String targetIban,
        BigDecimal amount,
        TransferType transferType,
        LocalDate bookingDate,
        LocalDate valueDate
){
}
