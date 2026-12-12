package com.cetinckaya.mizan.ledger;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class LedgerController {
    private final LedgerService ledgerService;


    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/accounts/{accountId}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable Long accountId)
    {
        BigDecimal balance = ledgerService.getBalance(accountId);

        BalanceResponse response =  new BalanceResponse(accountId, balance);

        return  ResponseEntity.ok(response);
    }

    @GetMapping("/accounts/{accountId}/statement")
    public ResponseEntity<List<StatementLine>> getStatement(@PathVariable Long accountId)
    {
        return ResponseEntity.ok(ledgerService.getStatement(accountId));
    }

}
