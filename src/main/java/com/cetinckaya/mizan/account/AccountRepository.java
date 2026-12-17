package com.cetinckaya.mizan.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByIban(String iban);

    @Query(value = "SELECT max_amount FROM account_limit "
            + "WHERE account_id = :accountId AND transfer_type = :transferType",
            nativeQuery = true)
    Optional<BigDecimal> findTransferLimit(
            @Param("accountId") Long accountId,
            @Param("transferType") String transferType
    );

    //hesabın satırını transaction bitene kadar kilitler
    @Query(value = "SELECT account_id FROM account WHERE account_id = :accountId FOR UPDATE", nativeQuery = true)
    Optional<Long> lockById(
            @Param("accountId") Long accountId
    );
}
