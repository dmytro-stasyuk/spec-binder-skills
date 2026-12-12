package com.example.bank.account;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Currency;

@Service
public class AccountService {

    private final AccountRepository accounts;
    private final BankProperties properties;

    public AccountService(AccountRepository accounts, BankProperties properties) {
        this.accounts = accounts;
        this.properties = properties;
    }

    public Account open(String id, String holder, Currency currency, BigDecimal openingBalance) {
        return accounts.save(new Account(id, holder, currency, openingBalance, properties.defaultDailyLimit()));
    }

    public Account get(String id) {
        return accounts.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
    }

    public Account deposit(String id, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new InvalidAmountException("A deposit must be a positive amount");
        }
        Account account = get(id);
        account.credit(amount);
        return account;
    }

    public void changeDailyLimit(String id, BigDecimal dailyLimit) {
        get(id).setDailyLimit(dailyLimit);
    }
}
