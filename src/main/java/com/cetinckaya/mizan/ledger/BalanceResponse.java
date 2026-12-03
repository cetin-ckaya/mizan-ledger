package com.cetinckaya.mizan.ledger;

import java.math.BigDecimal;

public record BalanceResponse(
        Long accountId,
        BigDecimal balance
) {
}
