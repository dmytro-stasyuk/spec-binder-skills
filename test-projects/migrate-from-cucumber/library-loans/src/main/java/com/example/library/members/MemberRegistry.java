package com.example.library.members;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.regex.Pattern;

/** Registers members and hands out card numbers: C-0001, C-0002 and so on. */
public class MemberRegistry {

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    private final Map<String, Member> members = new LinkedHashMap<>();

    public Member register(MemberProfile profile) {
        if (profile.name() == null || profile.name().isBlank()) {
            throw new RegistrationRefusedException("a name is required");
        }
        MembershipTier tier = profile.tier() == null ? MembershipTier.STANDARD : profile.tier();
        return register(FullName.parse(profile.name()), profile.email(), tier);
    }

    public Member register(FullName name, String email, MembershipTier tier) {
        if (email == null || !EMAIL.matcher(email).matches()) {
            throw new RegistrationRefusedException("the email address is not valid");
        }
        String cardNumber = String.format("C-%04d", members.size() + 1);
        Member member = new Member(cardNumber, name, email, tier);
        members.put(cardNumber, member);
        return member;
    }

    public Optional<Member> find(String cardNumber) {
        return Optional.ofNullable(members.get(cardNumber));
    }

    public Member get(String cardNumber) {
        return find(cardNumber).orElseThrow(() -> new NoSuchElementException("No member has card " + cardNumber));
    }
}
