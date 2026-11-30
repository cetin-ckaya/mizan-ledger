
CREATE SEQUENCE account_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE account(
    account_id NUMBER,
    iban VARCHAR2(34) NOT NULL,
    customer_id NUMBER,
    currency CHAR(3) NOT NULL,
    account_type VARCHAR2(20) NOT NULL,
    status VARCHAR2(20) NOT NULL,
    opened_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,
    version NUMBER DEFAULT 0 NOT NULL,

    CONSTRAINT pk_account PRIMARY KEY(account_id),
    CONSTRAINT uk_account_iban UNIQUE(iban),
    CONSTRAINT ck_account_currency CHECK ( currency IN ('TRY', 'USD', 'EUR')),
    CONSTRAINT ck_account_type CHECK ( account_type IN ('VADESIZ', 'VADELI', 'INTERNAL')),
    CONSTRAINT ck_account_status CHECK ( status IN ('ACTIVE', 'BLOCKED', 'CLOSED') ),
    -- Bank-owned (INTERNAL) accounts have no customer; every other account must have one.
    CONSTRAINT ck_account_customer CHECK (
        (account_type = 'INTERNAL' AND customer_id IS NULL)
        OR
        (account_type <> 'INTERNAL' AND customer_id IS NOT NULL))
);
