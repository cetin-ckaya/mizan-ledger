CREATE SEQUENCE ledger_line_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE ledger_line(
    line_id NUMBER,
    entry_id NUMBER NOT NULL ,
    account_id NUMBER NOT NULL,
    direction CHAR(1) NOT NULL,
    amount NUMBER(19,4) NOT NULL,
    currency CHAR(3) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,

    CONSTRAINT pk_ledger_line PRIMARY KEY(line_id),
    CONSTRAINT fk_ledger_line_entry_id FOREIGN KEY(entry_id) REFERENCES journal_entry(entry_id),
    CONSTRAINT fk_ledger_line_account_id FOREIGN KEY(account_id) REFERENCES account(account_id),
    CONSTRAINT ck_ledger_line_direction CHECK ( direction IN ('D','C') ),
    CONSTRAINT ck_ledger_line_amount CHECK ( amount > 0 ),
    CONSTRAINT ck_ledger_line_currency CHECK ( currency IN ('TRY', 'USD', 'EUR') )


);