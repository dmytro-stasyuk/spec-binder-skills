package com.example.library.fines;

import com.example.library.members.MembershipTier;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Works out the fine for one book returned late. */
public class FineCalculator {

    private static final BigDecimal HALF = new BigDecimal("0.5");

    private final FineTariff tariff;

    public FineCalculator(FineTariff tariff) {
        this.tariff = tariff;
    }

    public BigDecimal fineFor(long daysLate, MembershipTier tier) {
        long chargeableDays = Math.max(0, daysLate - tariff.graceDays());
        BigDecimal fine = tariff.dailyRate()
                .multiply(BigDecimal.valueOf(chargeableDays))
                .min(tariff.capPerBook());
        if (tier == MembershipTier.STUDENT) {
            fine = fine.multiply(HALF);
        }
        return fine.setScale(2, RoundingMode.HALF_EVEN);
    }
}
