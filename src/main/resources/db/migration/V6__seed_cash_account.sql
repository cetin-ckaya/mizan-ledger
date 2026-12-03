-- Bankanın kasa hesabı: nakit yatırmalarda D tarafı.
-- INTERNAL hesabın müşterisi yok (ck_account_customer).
INSERT INTO account (account_id, iban, customer_id, currency, account_type, status)
VALUES (account_seq.NEXTVAL,
        'MZN-KASA-TRY',
        null,
        'TRY',
        'INTERNAL',
        'ACTIVE');