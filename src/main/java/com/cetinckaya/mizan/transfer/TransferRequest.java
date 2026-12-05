package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.ledger.TransferType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(

        @NotBlank
        @Size(max = 34)
        String sourceIban,

        @NotBlank
        @Size(max = 34)
        String targetIban,

        @NotNull
        @Positive
        //anotasyon NUMBER(19,4)'ün Java karşılığı
        @Digits(integer = 15, fraction = 4)
        BigDecimal amount,

        @NotNull
        TransferType transferType,

        @Size(max = 200)
        String description,

        @NotBlank
        @Size(max = 64)
        String idempotencyKey
) {
}
