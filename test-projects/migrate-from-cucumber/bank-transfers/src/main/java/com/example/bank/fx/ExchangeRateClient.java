package com.example.bank.fx;

import java.math.BigDecimal;
import java.util.Currency;

/** Source of the current exchange rates. */
public interface ExchangeRateClient {

    /**
     * How many units of {@code to} one unit of {@code from} buys right now.
     *
     * @throws ExchangeRateUnavailableException when there is no rate for the pair
     */
    BigDecimal rateBetween(Currency from, Currency to);
}
