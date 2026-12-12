package com.example.library.members;

/** What a visitor fills in on the website to register for a library card. */
public record MemberProfile(String name, String email, MembershipTier tier) {
}
