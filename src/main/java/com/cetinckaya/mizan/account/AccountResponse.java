package com.cetinckaya.mizan.account;

import com.cetinckaya.mizan.common.Currency;
import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;

//Response'ta validasyon anotasyonu gerekmez, çünkü bu veriyi istemciden almıyoruz, biz üretiyoruz.
public record AccountResponse(
        Long id,

        String iban,

        Long customerId,

        Currency currency,

        AccountType accountType,

        AccountStatus status,

        OffsetDateTime openedAt
) { }
