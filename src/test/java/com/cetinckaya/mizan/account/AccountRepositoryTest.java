package com.cetinckaya.mizan.account;


import com.cetinckaya.mizan.TestcontainersConfiguration;
import com.cetinckaya.mizan.common.Currency;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration.class)
public class AccountRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesAndReadsAccount()
    {
        Account account = new Account(
                "TR330006100519786457841326",
                1L,
                Currency.TRY,
                AccountType.VADESIZ,
                AccountStatus.ACTIVE
        );

        // Kaydet ve veritabanından ID'si dolmuş halini 'saved' değişkenine al
        Account saved = accountRepository.save(account);

        entityManager.flush();   // biriken INSERT'i şimdi veritabanına gönder
        entityManager.clear();   // hafızayı boşalt; sonraki okuma veritabanından gelsin

        Account found = accountRepository.findById(saved.getId())
                .orElseThrow();

        assertEquals(account.getIban(), found.getIban());
        assertEquals(account.getCurrency(), found.getCurrency());
        assertEquals(account.getStatus(), found.getStatus());


    }


}
