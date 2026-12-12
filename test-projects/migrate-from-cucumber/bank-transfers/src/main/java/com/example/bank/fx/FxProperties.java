package com.example.bank.fx;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param baseUrl where the exchange-rate service answers
 */
@ConfigurationProperties(prefix = "bank.fx")
public record FxProperties(String baseUrl) {
}
