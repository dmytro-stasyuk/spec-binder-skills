package com.example.library.fines;

import com.example.library.members.MembershipTier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FineCalculatorTest {

    private final FineCalculator calculator = new FineCalculator(FineTariff.standard());

    @ParameterizedTest(name = "{0} days late costs {1}")
    @CsvSource({
            "0, 0.00",
            "2, 0.00",
            "3, 0.25",
            "42, 10.00",
            "400, 10.00"
    })
    void standardMembersPayTheFullTariff(long daysLate, BigDecimal fine) {
        assertEquals(fine, calculator.fineFor(daysLate, MembershipTier.STANDARD));
    }

    @ParameterizedTest(name = "a student {0} days late pays {1}")
    @CsvSource({
            "4, 0.25",
            "7, 0.62",
            "9, 0.88",
            "90, 5.00"
    })
    void studentsPayHalfRoundedToTheEvenCent(long daysLate, BigDecimal fine) {
        assertEquals(fine, calculator.fineFor(daysLate, MembershipTier.STUDENT));
    }
}
