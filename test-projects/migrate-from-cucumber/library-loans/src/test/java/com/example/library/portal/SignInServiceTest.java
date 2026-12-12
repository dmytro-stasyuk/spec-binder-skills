package com.example.library.portal;

import com.example.library.members.FullName;
import com.example.library.members.MemberRegistry;
import com.example.library.members.MembershipTier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignInServiceTest {

    private final MemberRegistry members = new MemberRegistry();
    private final SignInService portal = new SignInService(members);
    private String card;

    @BeforeEach
    void registerAMember() {
        card = members.register(FullName.parse("Sam Reader"), "sam@example.com", MembershipTier.STANDARD)
                .cardNumber();
        portal.setPin(card, "4321");
    }

    @Test
    void theRightPinSignsIn() {
        assertTrue(portal.signIn(card, "4321").signedIn());
        assertTrue(portal.isSignedIn(card));
    }

    @Test
    void aSuccessfulSignInResetsTheFailedAttempts() {
        portal.signIn(card, "0000");
        portal.signIn(card, "0000");
        portal.signIn(card, "4321");
        portal.signIn(card, "0000");

        assertTrue(portal.signIn(card, "4321").signedIn());
    }

    @Test
    void threeWrongPinsLockTheAccountUntilTheDeskUnlocksIt() {
        for (int i = 0; i < SignInService.ATTEMPTS_BEFORE_LOCKOUT; i++) {
            portal.signIn(card, "0000");
        }

        SignInResult locked = portal.signIn(card, "4321");
        assertFalse(locked.signedIn());
        assertEquals(SignInService.LOCKED, locked.message());

        portal.unlock(card);
        assertTrue(portal.signIn(card, "4321").signedIn());
    }
}
