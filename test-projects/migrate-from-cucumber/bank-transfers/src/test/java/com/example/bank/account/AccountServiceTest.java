package com.example.bank.account;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountServiceTest {

    private static final Currency EUR = Currency.getInstance("EUR");

    private final AccountService accountService =
            new AccountService(new AccountRepository(), new BankProperties(new BigDecimal("2500.00")));

    @Test
    void newAccountGetsTheDefaultDailyLimit() {
        Account account = accountService.open("A-1", "Dana", EUR, new BigDecimal("10.00"));

        assertThat(account.getDailyLimit()).isEqualByComparingTo("2500.00");
    }

    @Test
    void depositAddsToTheBalance() {
        accountService.open("A-1", "Dana", EUR, new BigDecimal("10.00"));

        accountService.deposit("A-1", new BigDecimal("5.25"));

        assertThat(accountService.get("A-1").getBalance()).isEqualByComparingTo("15.25");
    }

    @Test
    void negativeDepositIsRefused() {
        accountService.open("A-1", "Dana", EUR, new BigDecimal("10.00"));

        assertThatThrownBy(() -> accountService.deposit("A-1", new BigDecimal("-1.00")))
                .isInstanceOf(InvalidAmountException.class);
    }

    @Test
    void unknownAccountIsNotFound() {
        assertThatThrownBy(() -> accountService.get("NOPE")).isInstanceOf(AccountNotFoundException.class);
    }
}
