package com.example.library.staff;

/** A member of the library's staff. */
public record Staff(String name, Role role) {

    public boolean isAdministrator() {
        return role == Role.ADMINISTRATOR;
    }
}
