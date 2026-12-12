package com.example.library.steps;

import com.example.library.portal.SignInResult;
import com.example.library.portal.SignInService;
import com.example.library.support.LibraryWorld;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PortalSignInStepdefs {

    private final LibraryWorld world;
    private final SignInService portal;
    private SignInResult result;

    public PortalSignInStepdefs(LibraryWorld world, SignInService portal) {
        this.world = world;
        this.portal = portal;
    }

    @Given("the member has set the PIN {int}")
    public void theMemberHasSetThePin(int pin) {
        portal.setPin(cardNumber(), Integer.toString(pin));
    }

    @When("the member signs in with the PIN {int}")
    public void theMemberSignsIn(int pin) {
        result = portal.signIn(cardNumber(), Integer.toString(pin));
    }

    @When("the member signs in with the PIN {int} {int} time(s) in a row")
    public void theMemberSignsInRepeatedly(int pin, int times) {
        for (int i = 0; i < times; i++) {
            theMemberSignsIn(pin);
        }
    }

    @When("the member signs out")
    public void theMemberSignsOut() {
        portal.signOut(cardNumber());
    }

    @Then("the member sees the portal home page")
    public void theMemberSeesThePortalHomePage() {
        assertTrue(result.signedIn(), result.message());
        assertTrue(portal.isSignedIn(cardNumber()));
    }

    @Then("the sign-in is rejected with {string}")
    public void theSignInIsRejectedWith(String message) {
        assertFalse(result.signedIn(), "The member was signed in");
        assertEquals(message, result.message());
    }

    private String cardNumber() {
        return world.member().cardNumber();
    }
}
