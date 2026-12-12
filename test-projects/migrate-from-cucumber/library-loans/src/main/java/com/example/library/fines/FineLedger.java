package com.example.library.fines;

import com.example.library.staff.Staff;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The fines each member owes. */
public class FineLedger {

    private final Map<String, List<Fine>> finesByCard = new HashMap<>();

    public void charge(String cardNumber, BigDecimal amount, String reason) {
        if (amount.signum() > 0) {
            finesByCard.computeIfAbsent(cardNumber, card -> new ArrayList<>()).add(new Fine(amount, reason));
        }
    }

    public BigDecimal outstanding(String cardNumber) {
        return finesByCard.getOrDefault(cardNumber, List.of()).stream()
                .map(Fine::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.UNNECESSARY);
    }

    public List<Fine> finesOf(String cardNumber) {
        return List.copyOf(finesByCard.getOrDefault(cardNumber, List.of()));
    }

    /** Clears everything the member owes. Only an administrator may do this. */
    public void waiveAll(String cardNumber, Staff by) {
        if (!by.isAdministrator()) {
            throw new NotAuthorisedException("only an administrator can waive fines");
        }
        finesByCard.remove(cardNumber);
    }

    public record Fine(BigDecimal amount, String reason) {
    }
}
