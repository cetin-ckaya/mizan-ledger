package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.account.AccountService;
import com.cetinckaya.mizan.ledger.LedgerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {
    private final AccountService accountService;
    private final LedgerService ledgerService;


    public TransferService(AccountService accountService, LedgerService ledgerService) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
    }

    /*
    Varsayılan propagation REQUIRED: "Açık bir transaction varsa ona katıl, yoksa yeni aç."
    Ledger yazımı transferin transaction'ına katılır. Ledger'da hata çıkarsa transferin tamamı geri alınır. İstediğimiz de bu.
     */
    @Transactional
    public TransferResponse transfer(TransferRequest transferRequest) {
        /*
        Kaynak ve hedef hesabı IBAN ile bul
        Kurallar: hesaplar ACTIVE mi, para birimleri aynı mı, kaynak ≠ hedef
        Journal entry ve iki satırı yaz (LedgerService)
        Cevabı dön
         */

        throw new UnsupportedOperationException("Gün 14");
    }
}
