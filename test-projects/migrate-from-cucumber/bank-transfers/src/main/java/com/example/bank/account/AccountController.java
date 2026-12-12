package com.example.bank.account;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{id}")
    public AccountView account(@PathVariable String id) {
        Account account = accountService.get(id);
        return new AccountView(account.getId(), account.getHolder(), account.getCurrency().getCurrencyCode(),
                account.getBalance(), account.getDailyLimit());
    }

    public record AccountView(String account, String holder, String currency, BigDecimal balance,
                              BigDecimal dailyLimit) {
    }
}
