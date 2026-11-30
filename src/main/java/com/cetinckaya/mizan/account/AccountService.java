package com.cetinckaya.mizan.account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {

        /* veritabanındaki ck_account_customer CHECK kısıtıyla
        birebir aynı kuralı uygulama katmanında yakalayarak IllegalArgumentException fırlatır.
         */
        validateCustomerRule(request.accountType(),request.customerId());

        Account account = new Account(
                request.iban(),
                request.customerId(),
                request.currency(),
                request.accountType(),
                AccountStatus.ACTIVE
        );

        Account saved = accountRepository.saveAndFlush(account);

        return new AccountResponse(
                saved.getId(),
                saved.getIban(),
                saved.getCustomerId(),
                saved.getCurrency(),
                saved.getAccountType(),
                saved.getStatus(),
                saved.getOpenedAt()
        );


    }

    private void validateCustomerRule(AccountType accountType, Long customerId) {
        if (accountType == AccountType.INTERNAL && customerId != null) {
            throw new IllegalArgumentException("INTERNAL hesaplarda customerId boş (null) olmalıdır.");
        }
        if (accountType != AccountType.INTERNAL && customerId == null) {
            throw new IllegalArgumentException("INTERNAL dışındaki hesaplarda customerId zorunludur.");
        }
    }
}
