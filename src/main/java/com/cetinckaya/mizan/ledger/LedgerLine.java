package com.cetinckaya.mizan.ledger;


import com.cetinckaya.mizan.common.Currency;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "ledger_line")
public class LedgerLine {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "ledger_line_seq_gen")
    @SequenceGenerator(
            name = "ledger_line_seq_gen",
            sequenceName = "ledger_line_seq",
            allocationSize = 1)
    @Column(name = "line_id")
    private Long id;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "entry_id") //@JoinColumn ise ilişki kolonu için kullanılır
    private JournalEntry entry;

    @Column(name = "account_id")
    private Long accountId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "direction", length = 1)
    private Direction direction;

    @Column(name = "amount", precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "currency", length = 3)
    private Currency currency;

    @Column(name = "created_at",
        insertable = false,
        updatable = false)
    private OffsetDateTime createdAt;

    public JournalEntry getEntry() {
        return entry;
    }

    public Long getId() {
        return id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public Direction getDirection() {
        return direction;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public LedgerLine(JournalEntry entry, Long accountId, Direction direction, BigDecimal amount, Currency currency) {
        this.entry = entry;
        this.accountId = accountId;
        this.direction = direction;
        if (amount.signum() <= 0) {throw new IllegalArgumentException("Amount must be positive");}
        if (amount.scale() > 4) {throw new IllegalArgumentException("Amount must have at most 4 decimal places");}
        this.amount = amount;
        this.currency = currency;
    }

    protected LedgerLine() {}
}
