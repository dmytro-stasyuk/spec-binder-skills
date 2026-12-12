package com.example.library.members;

/** A registered member of the library, known by the number on their library card. */
public record Member(String cardNumber, FullName name, String email, MembershipTier tier) {
}
