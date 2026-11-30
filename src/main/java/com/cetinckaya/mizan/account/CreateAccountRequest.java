package com.cetinckaya.mizan.account;

import com.cetinckaya.mizan.common.Currency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @Size(max = 34)
        @NotBlank
        String iban,

        Long customerId,

        @NotNull
        Currency currency,

        @NotNull
        AccountType accountType

) { }
