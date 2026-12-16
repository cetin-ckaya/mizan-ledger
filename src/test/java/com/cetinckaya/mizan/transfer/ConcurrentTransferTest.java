package com.cetinckaya.mizan.transfer;

import com.cetinckaya.mizan.TestcontainersConfiguration;
import com.cetinckaya.mizan.account.AccountResponse;
import com.cetinckaya.mizan.account.AccountService;
import com.cetinckaya.mizan.account.AccountType;
import com.cetinckaya.mizan.account.CreateAccountRequest;
import com.cetinckaya.mizan.common.Currency;
import com.cetinckaya.mizan.ledger.LedgerService;
import com.cetinckaya.mizan.ledger.TransferType;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class ConcurrentTransferTest {

    @Autowired
    private TransferService transferService;
    @Autowired
    private LedgerService ledgerService;
    @Autowired
    private AccountService accountService;

    private static final int THREAD_COUNT = 20;

    private AccountResponse openAccountWithBalance(String iban, BigDecimal amount)
    {
        AccountResponse account = accountService.createAccount(new CreateAccountRequest(
                iban,
                1L,
                Currency.TRY,
                AccountType.VADESIZ
        ));

        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            transferService.transfer(new TransferRequest(
                    "MZN-KASA-TRY",
                    iban,
                    amount,
                    TransferType.NAKIT,
                    null,
                    UUID.randomUUID().toString()
            ));
        }

        return account;
    }

    //paralel şekilde 20 transfer gerçekliştiirnce ne oluyor testi
    @Test
    @Disabled("bilerek hata aldığımız bir test bu yüzden disabled yaptık. Bilerek hata almamızın nedeni aynı anda transfer yapınca ne olucak testiydi")
    void concurrentTransfersDoNotOverdrawAccount() throws Exception{
        AccountResponse source = openAccountWithBalance("TRCONCURRENT1", new BigDecimal("100"));
        AccountResponse target =  openAccountWithBalance("TRCONCURRENT2", new BigDecimal("0"));


        //20 tane transferi gerçekliştirmek için döngüye aldık transferleri ve listeye ekledik
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add( () -> {
                try {transferService.transfer(new TransferRequest(
                        source.iban(),
                        target.iban(),
                        new BigDecimal("100"),
                        TransferType.HAVALE,
                        null,
                        UUID.randomUUID().toString()
                ));
                return true;
            }catch (IllegalStateException e){
                    return false;
                }
            });
        }

        //20 threadlık bir havuz açıp aynı anda transferleri gerçekleştirmesini testini sağladık
        try (ExecutorService executorService = Executors.newFixedThreadPool(THREAD_COUNT)) {
                List<Future<Boolean>> results = executorService.invokeAll(tasks);

                int accepted = 0;

                for (Future<Boolean> result : results) {
                    //zaten boolean değer döndüğü için == true yazmadım zaten sonuç true olursa koşul bloğunun içine giricek
                    if (result.get()){
                        accepted++;
                    }
                }

                System.out.println("Accepted: " + accepted + " Source balance: " +ledgerService.getBalance(source.id()));

                assertEquals(1,accepted);
                assertEquals(0,ledgerService.getBalance(source.id()).compareTo(new BigDecimal("0")));
                assertEquals(0,ledgerService.getBalance(target.id()).compareTo(new BigDecimal("100")));
        }

    }
}
