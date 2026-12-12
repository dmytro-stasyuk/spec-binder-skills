package com.example.bank.account;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String accountId) {
        super("No account " + accountId);
    }
}
