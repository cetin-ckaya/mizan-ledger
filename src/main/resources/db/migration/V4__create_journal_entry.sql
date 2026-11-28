CREATE SEQUENCE journal_entry_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE reference_no_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE journal_entry(
    entry_id NUMBER,
    reference_no VARCHAR2(40) NOT NULL,
    transfer_type VARCHAR2(10) NOT NULL,
    description VARCHAR2(200),
    booking_date DATE NOT NULL,
    value_date DATE NOT NULL,
    idempotency_key VARCHAR2(64),
    reverses_entry NUMBER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT SYSTIMESTAMP NOT NULL,


    CONSTRAINT pk_journal_entry PRIMARY KEY(entry_id),
    CONSTRAINT uk_journal_entry_reference_no UNIQUE(reference_no),
    CONSTRAINT uk_journal_entry_idempotency_key UNIQUE(idempotency_key),
    CONSTRAINT ck_journal_entry_type CHECK ( transfer_type IN ('NAKIT', 'HAVALE', 'EFT','FAST')),
    /* reverses_entry → journal_entry(entry_id). Tablo kendisine referans veriyor.*/
    CONSTRAINT fk_journal_entry_reverses FOREIGN KEY(reverses_entry) REFERENCES journal_entry(entry_id),
    /* zaten iptal edilmiş olan işlem başka bir işlemde tekrardan iptal edilmesin diye kontrol eder.
       Eğerki farklı işlemlerde aynı id li işlem reverses edilirse hata fırlatır */
    CONSTRAINT uk_journal_entry_reverses UNIQUE(reverses_entry),
    /* o an yapılan işlem için farklı bir işlem reverses edilmesi gerekiyorsa
       reverses edilen işlemin o anki işlem ile çakışmaması için check ediyoruz
     */
    CONSTRAINT ck_journal_entry_self_reverse CHECK (
        reverses_entry IS NULL OR reverses_entry <> entry_id
        )
);