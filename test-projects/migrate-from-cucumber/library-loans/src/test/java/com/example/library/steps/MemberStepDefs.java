package com.example.library.steps;

import com.example.library.members.FullName;
import com.example.library.members.Member;
import com.example.library.members.MemberProfile;
import com.example.library.members.MemberRegistry;
import com.example.library.members.MembershipTier;
import com.example.library.members.RegistrationRefusedException;
import com.example.library.support.LibraryWorld;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MemberStepDefs {

    private final LibraryWorld world;
    private final MemberRegistry registry;

    public MemberStepDefs(LibraryWorld world, MemberRegistry registry) {
        this.world = world;
        this.registry = registry;
    }

    @Given("{word} is a {word} member")
    public void isAMember(String name, String tier) {
        MembershipTier membershipTier = MembershipTier.valueOf(tier.toUpperCase(Locale.ROOT));
        Member member = registry.register(
                FullName.parse(name), name.toLowerCase(Locale.ROOT) + "@example.com", membershipTier);
        world.meet(name, member);
    }

    @When("a visitor registers with this profile:")
    public void aVisitorRegistersWithThisProfile(MemberProfile profile) {
        try {
            world.meet(profile.name(), registry.register(profile));
        } catch (RegistrationRefusedException e) {
            world.refused(e);
        }
    }

    @When("a visitor registers as {string} {string} {string}")
    public void aVisitorRegistersAs(String first, String middle, String last) {
        FullName name = middle.isEmpty()
                ? new FullName(first, null, last)
                : new FullName(first, middle, last);
        world.meet(first, registry.register(name, first.toLowerCase(Locale.ROOT) + "@example.com",
                MembershipTier.STANDARD));
    }

    @Then("the library card shows:")
    public void theLibraryCardShows(Map<String, String> expected) {
        Member member = world.member();
        Map<String, String> card = new LinkedHashMap<>();
        card.put("card number", member.cardNumber());
        card.put("name", member.name().cardName());
        card.put("tier", member.tier().name().toLowerCase(Locale.ROOT));
        card.put("loan limit", Integer.toString(member.tier().loanLimit()));
        card.keySet().retainAll(expected.keySet());
        assertEquals(expected, card);
    }

    @Then("the name on the card is {string}")
    public void theNameOnTheCardIs(String name) {
        assertEquals(name, world.member().name().cardName());
    }
}
