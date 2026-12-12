package com.example.bank.transfer;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A completed transfer. {@code amount} is in the sender's currency, {@code convertedAmount} in the receiver's.
 */
public record Transfer(
        String id,
        String fromAccount,
        String toAccount,
        BigDecimal amount,
        String currency,
        BigDecimal convertedAmount,
        String receiverCurrency,
        LocalDate date,
        Status status) {

    public enum Status {
        COMPLETED
    }
}
