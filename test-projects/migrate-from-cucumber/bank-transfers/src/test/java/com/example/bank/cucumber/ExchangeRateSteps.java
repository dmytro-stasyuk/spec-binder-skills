package com.example.bank.cucumber;

import com.example.bank.fx.ExchangeRateClient;
import com.example.bank.fx.ExchangeRateUnavailableException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.net.ConnectException;
import java.util.Currency;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Steps that set up, and check, the mocked exchange-rate service. */
public class ExchangeRateSteps {

    @Autowired
    private ExchangeRateClient exchangeRateClient;

    @Given("the exchange rate from {string} to {string} is {bigdecimal}")
    public void theExchangeRateIs(String from, String to, BigDecimal rate) {
        when(exchangeRateClient.rateBetween(Currency.getInstance(from), Currency.getInstance(to))).thenReturn(rate);
    }

    @Given("no exchange rate is available from {string} to {string}")
    public void noExchangeRateIsAvailable(String from, String to) {
        Currency fromCurrency = Currency.getInstance(from);
        Currency toCurrency = Currency.getInstance(to);
        when(exchangeRateClient.rateBetween(fromCurrency, toCurrency))
                .thenThrow(new ExchangeRateUnavailableException(fromCurrency, toCurrency, null));
    }

    @Given("the exchange rate service is down")
    public void theExchangeRateServiceIsDown() {
        when(exchangeRateClient.rateBetween(any(), any())).thenAnswer(call -> {
            throw new ExchangeRateUnavailableException(call.getArgument(0), call.getArgument(1),
                    new ConnectException("Connection refused"));
        });
    }

    @Then("the exchange rate service was asked {int} time(s) for {string} to {string}")
    public void theExchangeRateServiceWasAsked(int times, String from, String to) {
        verify(exchangeRateClient, times(times)).rateBetween(Currency.getInstance(from), Currency.getInstance(to));
    }
}
