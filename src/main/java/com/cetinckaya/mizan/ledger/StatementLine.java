package com.cetinckaya.mizan.ledger;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface StatementLine {

    //Kısacası projection'da getter adı = SQL alias'ı olmalı, harfi harfine.
    String getReferenceNo();

    String getTransferType();

    String getDirection();

    BigDecimal getAmount();

    BigDecimal getBalanceAfter();

    String getCounterpartyIban();

    String getDescription();

    LocalDateTime getBookingDate();

    LocalDateTime getValueDate();

    LocalDateTime getCreatedAt();
}
