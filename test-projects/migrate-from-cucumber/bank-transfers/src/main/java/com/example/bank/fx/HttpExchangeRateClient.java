package com.example.bank.fx;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Currency;

/** Asks the exchange-rate service for the current rate, over HTTP. */
@Component
public class HttpExchangeRateClient implements ExchangeRateClient {

    private final RestClient restClient;

    public HttpExchangeRateClient(RestClient.Builder builder, FxProperties properties) {
        this.restClient = builder.baseUrl(properties.baseUrl()).build();
    }

    @Override
    public BigDecimal rateBetween(Currency from, Currency to) {
        try {
            RateResponse response = restClient.get()
                    .uri("/rates/{from}/{to}", from.getCurrencyCode(), to.getCurrencyCode())
                    .retrieve()
                    .body(RateResponse.class);
            if (response == null || response.rate() == null) {
                throw new ExchangeRateUnavailableException(from, to, null);
            }
            return response.rate();
        } catch (RestClientException e) {
            throw new ExchangeRateUnavailableException(from, to, e);
        }
    }

    record RateResponse(String from, String to, BigDecimal rate) {
    }
}
