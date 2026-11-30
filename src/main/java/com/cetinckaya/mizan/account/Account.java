package com.cetinckaya.mizan.account;

import com.cetinckaya.mizan.common.Currency;
import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity()
@Table(name = "account")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
    generator = "account_seq_gen")
    @SequenceGenerator(
            name = "account_seq_gen",
            sequenceName = "account_seq",
            allocationSize = 1)
    @Column(name = "account_id")
    private Long id;

    @Column(name = "iban")
    private String iban;

    @Column(name = "customer_id")
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "currency",  length = 3)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type")
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AccountStatus status;

    @Generated
    @Column(name = "opened_at",
            insertable = false,
            updatable = false)
    private OffsetDateTime openedAt;

    @Column(name = "version")
    private Long version = 0L;

    /*
    Hibernate veritabanından satır okurken
    nesneyi boş constructor ile ayağa kaldırır
    ve alanları doldurur:
     */
    protected Account() {}

    public Long getId() {
        return id;
    }

    public String getIban() {
        return iban;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Currency getCurrency() {
        return currency;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public OffsetDateTime getOpenedAt() {
        return openedAt;
    }

    public Long getVersion() {
        return version;
    }

    public Account (String iban, Long customerId, Currency currency, AccountType accountType, AccountStatus status)
    {
        this.iban = iban;
        this.customerId = customerId;
        this.currency = currency;
        this.accountType = accountType;
        this.status = status;
    }
}
