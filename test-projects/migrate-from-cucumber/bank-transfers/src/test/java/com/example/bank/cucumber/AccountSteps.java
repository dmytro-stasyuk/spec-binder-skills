package com.example.bank.cucumber;

import com.example.bank.account.AccountService;
import com.example.bank.account.InvalidAmountException;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class AccountSteps {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransferContext context;

    @Given("the following accounts:")
    public void theFollowingAccounts(DataTable accounts) {
        for (Map<String, String> row : accounts.asMaps()) {
            accountService.open(row.get("account"), row.get("holder"), Currency.getInstance(row.get("currency")),
                    new BigDecimal(row.get("balance")));
            context.rememberAccount(row.get("holder"), row.get("account"));
        }
    }

    @Given("the daily transfer limit of {string} is {bigdecimal}")
    public void theDailyTransferLimitIs(String holder, BigDecimal limit) {
        accountService.changeDailyLimit(context.accountOf(holder), limit);
    }

    @When("{bigdecimal} is deposited into the account of {string}")
    public void isDepositedIntoTheAccountOf(BigDecimal amount, String holder) {
        try {
            accountService.deposit(context.accountOf(holder), amount);
        } catch (InvalidAmountException e) {
            context.refused(e);
        }
    }

    @Then("the deposit is refused with {string}")
    public void theDepositIsRefusedWith(String message) {
        assertThat(context.refusalMessage()).isEqualTo(message);
    }

    @Then("the balance of {string} is {bigdecimal}")
    public void theBalanceIs(String holder, BigDecimal expected) {
        assertThat(accountService.get(context.accountOf(holder)).getBalance())
                .as("balance of %s", holder)
                .isEqualByComparingTo(expected);
    }
}
