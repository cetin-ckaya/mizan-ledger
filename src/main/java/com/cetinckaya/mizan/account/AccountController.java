package com.cetinckaya.mizan.account;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /*
    @RequestBody: "İsteğin JSON gövdesini bu record'a çevir." Bunu Jackson yapar;
        JSON'daki "iban" anahtarı record'daki iban'a eşlenir.
    @Valid: "Çevirdikten sonra record'daki @NotBlank, @NotNull anotasyonlarını kontrol et."
        Bunu yazmazsan DTO'daki anotasyonlar hiç çalışmaz. Sık yapılan hata budur. Kural ihlal edilirse metoda hiç girilmez,
        Spring otomatik 400 döner.
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {

        /*AccountResponse türünde yazmamızın nedeni Service'teki metodun imzasına bak:
        public AccountResponse createAccount(...). Yani dönen şey bir AccountResponse
         */
        AccountResponse created = accountService.createAccount(request);

        //Gövdeye ne koyacaksın? İstemciye dönmek istediğin şey, yani 2. satırda aldığın değişken.
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }
}
