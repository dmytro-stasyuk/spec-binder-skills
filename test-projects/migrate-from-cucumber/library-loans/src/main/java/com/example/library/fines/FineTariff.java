package com.example.library.fines;

import java.math.BigDecimal;

/**
 * How much a late book costs: a daily rate charged after some days of grace, up to a cap per book.
 */
public record FineTariff(BigDecimal dailyRate, int graceDays, BigDecimal capPerBook) {

    /** The tariff the library's board agreed on: 0.25 a day after two days of grace, at most 10.00 a book. */
    public static FineTariff standard() {
        return new FineTariff(new BigDecimal("0.25"), 2, new BigDecimal("10.00"));
    }
}
