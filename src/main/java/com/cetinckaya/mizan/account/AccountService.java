package com.cetinckaya.mizan.account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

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

        return toResponse(saved);
    }

    private void validateCustomerRule(AccountType accountType, Long customerId) {
        if (accountType == AccountType.INTERNAL && customerId != null) {
            throw new IllegalArgumentException("INTERNAL hesaplarda customerId boş (null) olmalıdır.");
        }
        if (accountType != AccountType.INTERNAL && customerId == null) {
            throw new IllegalArgumentException("INTERNAL dışındaki hesaplarda customerId zorunludur.");
        }
    }


    @Transactional(readOnly = true)
    public AccountResponse getByIban(String iban) {
        Account account = accountRepository.findByIban(iban)
                .orElseThrow(() -> new AccountNotFoundException(iban));

        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public Optional<BigDecimal> findTransferLimit(Long accountId, String transferType)
    {
        return accountRepository.findTransferLimit(accountId, transferType);
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getIban(),
                account.getCustomerId(),
                account.getCurrency(),
                account.getAccountType(),
                account.getStatus(),
                account.getOpenedAt()
        );
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void lockAccount(Long accountId) {
        Optional<Long> lockedId = accountRepository.lockById(accountId);

        if (lockedId.isEmpty()) {
            throw new IllegalStateException("Account not found: " +accountId);
        }
    }
}
