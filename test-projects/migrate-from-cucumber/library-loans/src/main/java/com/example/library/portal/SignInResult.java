package com.example.library.portal;

/** What the portal tells a member who tries to sign in. */
public record SignInResult(boolean signedIn, String message) {

    static SignInResult success() {
        return new SignInResult(true, "Welcome back");
    }

    static SignInResult rejected(String message) {
        return new SignInResult(false, message);
    }
}
