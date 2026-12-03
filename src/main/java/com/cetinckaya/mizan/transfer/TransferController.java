package com.cetinckaya.mizan.transfer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;


    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }


    @PostMapping
    public ResponseEntity<TransferResponse> transfer (@Valid @RequestBody TransferRequest request) {

        TransferResponse created = transferService.transfer(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }
}
