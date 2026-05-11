/* Status.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Approved employment statuses for a Warden. Matches the employment_statuses lookup from the db project. Db stores them
as "Active", "OnLeave", "Terminated" but Java enum convention is all-caps with underscores, so we use ACTIVE, ON_LEAVE,
TERMINATED here. toLabel() converts back to db style for display + simulated payloads. */

package com.neonark.cli.domain;

public enum Status {

    ACTIVE,
    ON_LEAVE,
    TERMINATED;

    /* Returns label matching db ("OnLeave" instead of "ON_LEAVE"). Keeps simulated JSON and the table view consistent
    with what the real backend would expect. */
    public String toLabel() {
        switch (this) {
            case ACTIVE: return "Active";
            case ON_LEAVE: return "OnLeave";
            case TERMINATED: return "Terminated";
            default: return name(); // fallback, shouldn't reach this point unless a new value gets added without updating the switch
        }
    }

    /* Looks up a Status by either db label ("OnLeave") or enum name ("ON_LEAVE"), not case sensitive. CSV uses db labels
    but a user typing at the menu might type either. Returns null on no match, same as Role.fromInput. */
    public static Status fromInput(String input) {
        if (input == null) {
            return null;
        }
        String cleaned = input.trim(); // raw user input may haver stray spaces from copy-paste

        // Try the db label first since that's what the CSV uses
        for (Status status : values()) {
            if (status.toLabel().equalsIgnoreCase(cleaned)) {
                return status;
            }
        }

        // Fall back to enum name match so "ON_LEAVE" or "on_leave" also work
        String upper = cleaned.toUpperCase();
        for (Status status : values()) {
            if (status.name().equals(upper)) {
                return status;
            }
        }

        return null;
    }
}