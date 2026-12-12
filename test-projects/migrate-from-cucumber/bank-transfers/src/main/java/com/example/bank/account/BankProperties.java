package com.example.bank.account;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/**
 * @param defaultDailyLimit the most a new account may send in one day, in its own currency
 */
@ConfigurationProperties(prefix = "bank.accounts")
public record BankProperties(BigDecimal defaultDailyLimit) {

    public BankProperties {
        if (defaultDailyLimit == null) {
            defaultDailyLimit = new BigDecimal("5000.00");
        }
    }
}
