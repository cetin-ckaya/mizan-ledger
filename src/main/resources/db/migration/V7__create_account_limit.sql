-- Hesaba özel, işlem tipi bazında tek işlem üst limiti.
-- Satır yoksa hesaba özel limit yoktur; sadece genel kurallar (ör. TCMB FAST limiti) uygulanır.
CREATE TABLE account_limit (
                               account_id     NUMBER        NOT NULL,
                               transfer_type  VARCHAR2(10)  NOT NULL,
                               max_amount     NUMBER(19,4)  NOT NULL,

    -- Bileşik PK: bir hesabın her işlem tipi için EN FAZLA BİR limiti olabilir.
    -- (171, FAST) bir kez yazılabilir; (171, EFT) ayrı bir satırdır.
    -- Tek kolonlu bir line_id yerine iki kolon birlikte satırın kimliğini oluşturur.
                               CONSTRAINT pk_account_limit PRIMARY KEY (account_id, transfer_type),

                               CONSTRAINT fk_account_limit_account FOREIGN KEY (account_id) REFERENCES account (account_id),

    -- NAKIT yok: nakit yatırma Kasa'dan yapılıyor, müşteri limiti burada anlamsız.
                               CONSTRAINT ck_account_limit_type   CHECK (transfer_type IN ('HAVALE', 'EFT', 'FAST')),
                               CONSTRAINT ck_account_limit_amount CHECK (max_amount > 0)
);