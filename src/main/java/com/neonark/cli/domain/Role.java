/* Role.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Approved job roles for a Warden. Mirrors the roles lookup table from the db project. Enum so the compiler catches typos
like "Feild" or "trainee" before they reach the service layer. */

package com.neonark.cli.domain;

public enum Role {

    // Five roles seeded in the db project's roles table. Order matches the insert order so .values() comes back predictable.
    ADMIN,
    FIELD,
    RIFT,
    TRAINER,
    ASTRAL;

    /* Looks up a Role by name, not case sensitive. Menu collects role as raw text, doesn't fail just because someone
    typed "admin" instead of "Admin". Returns null on no match. caller decides what that means. */
    public static Role fromInput(String input) {
        if (input == null) {
            return null;
        }
        String cleaned = input.trim().toUpperCase(); // strip whitespace + normalize case so "admin" and "ADMIN" both match
        for (Role role : values()) {
            if (role.name().equals(cleaned)) {
                return role;
            }
        }
        return null;
    }
}