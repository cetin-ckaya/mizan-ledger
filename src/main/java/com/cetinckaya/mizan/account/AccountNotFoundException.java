package com.cetinckaya.mizan.account;

import com.cetinckaya.mizan.common.NotFoundException;

public class AccountNotFoundException extends NotFoundException {

    public AccountNotFoundException(String iban){
        super("Account Not Found: " +iban);
    }
}
