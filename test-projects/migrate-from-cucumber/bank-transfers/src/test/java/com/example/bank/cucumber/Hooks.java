package com.example.bank.cucumber;

import com.example.bank.account.AccountRepository;
import com.example.bank.fx.ExchangeRateClient;
import com.example.bank.transfer.TransferRepository;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;

public class Hooks {

    private final AccountRepository accounts;
    private final TransferRepository transfers;
    private final ExchangeRateClient exchangeRateClient;
    private final TransferContext context;

    public Hooks(AccountRepository accounts, TransferRepository transfers, ExchangeRateClient exchangeRateClient,
                 TransferContext context) {
        this.accounts = accounts;
        this.transfers = transfers;
        this.exchangeRateClient = exchangeRateClient;
        this.context = context;
    }

    /** The repositories are singletons that outlive a scenario: every scenario starts with an empty bank. */
    @Before
    public void startWithAnEmptyBank() {
        accounts.deleteAll();
        transfers.deleteAll();
    }

    /** A foreign-currency scenario that never asked for a rate didn't test what it says; the rates it set don't carry over. */
    @After("@fx")
    public void checkExchangeRatesWereUsed(Scenario scenario) {
        try {
            if (!scenario.isFailed()) {
                verify(exchangeRateClient, atLeastOnce()).rateBetween(any(), any());
            }
        } finally {
            reset(exchangeRateClient);
        }
    }

    @After
    public void attachLastResponseOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            context.lastResponseBody().ifPresent(body ->
                    scenario.attach(body, "application/json", "Last HTTP response"));
        }
    }
}
