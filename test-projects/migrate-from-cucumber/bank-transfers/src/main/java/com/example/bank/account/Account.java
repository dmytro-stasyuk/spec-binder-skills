package com.example.bank.account;

import java.math.BigDecimal;
import java.util.Currency;

/** A current account. Its balance is in the account's currency. */
public class Account {

    private final String id;
    private final String holder;
    private final Currency currency;
    private BigDecimal balance;
    private BigDecimal dailyLimit;

    public Account(String id, String holder, Currency currency, BigDecimal balance, BigDecimal dailyLimit) {
        this.id = id;
        this.holder = holder;
        this.currency = currency;
        this.balance = balance;
        this.dailyLimit = dailyLimit;
    }

    public String getId() {
        return id;
    }

    public String getHolder() {
        return holder;
    }

    public Currency getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public BigDecimal getDailyLimit() {
        return dailyLimit;
    }

    public void setDailyLimit(BigDecimal dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public void credit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        balance = balance.subtract(amount);
    }
}
