package com.example.bank.fx;

import java.util.Currency;

public class ExchangeRateUnavailableException extends RuntimeException {

    public ExchangeRateUnavailableException(Currency from, Currency to, Throwable cause) {
        super("No exchange rate available from " + from + " to " + to, cause);
    }
}
