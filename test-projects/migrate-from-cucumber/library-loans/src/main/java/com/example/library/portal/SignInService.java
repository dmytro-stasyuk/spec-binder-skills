package com.example.library.portal;

import com.example.library.members.MemberRegistry;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Signs members in to the library portal with their card number and PIN. */
public class SignInService {

    public static final int ATTEMPTS_BEFORE_LOCKOUT = 3;

    static final String WRONG_CREDENTIALS = "Card number or PIN is wrong";
    static final String LOCKED = "Your account is locked. Ask at the loan desk.";

    private final MemberRegistry members;
    private final Map<String, String> pins = new HashMap<>();
    private final Map<String, Integer> failedAttempts = new HashMap<>();
    private final Set<String> signedIn = new HashSet<>();

    public SignInService(MemberRegistry members) {
        this.members = members;
    }

    public void setPin(String cardNumber, String pin) {
        members.get(cardNumber);
        if (!pin.matches("\\d{4,6}")) {
            throw new IllegalArgumentException("A PIN has 4 to 6 digits");
        }
        pins.put(cardNumber, pin);
    }

    public SignInResult signIn(String cardNumber, String pin) {
        if (failedAttempts.getOrDefault(cardNumber, 0) >= ATTEMPTS_BEFORE_LOCKOUT) {
            return SignInResult.rejected(LOCKED);
        }
        if (members.find(cardNumber).isEmpty() || !pin.equals(pins.get(cardNumber))) {
            failedAttempts.merge(cardNumber, 1, Integer::sum);
            return SignInResult.rejected(WRONG_CREDENTIALS);
        }
        failedAttempts.remove(cardNumber);
        signedIn.add(cardNumber);
        return SignInResult.success();
    }

    public void signOut(String cardNumber) {
        signedIn.remove(cardNumber);
    }

    public boolean isSignedIn(String cardNumber) {
        return signedIn.contains(cardNumber);
    }

    /** Lets the desk unlock an account after checking the member's identity. */
    public void unlock(String cardNumber) {
        failedAttempts.remove(cardNumber);
    }
}
