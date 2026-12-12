package com.example.library.members;

/** What a member pays for, and so how many books they can have on loan at once. */
public enum MembershipTier {
    STANDARD(3),
    STUDENT(5),
    PREMIUM(10);

    private final int loanLimit;

    MembershipTier(int loanLimit) {
        this.loanLimit = loanLimit;
    }

    public int loanLimit() {
        return loanLimit;
    }
}
