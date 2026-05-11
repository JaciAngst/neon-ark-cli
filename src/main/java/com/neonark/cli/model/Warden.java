/* Warden.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Plain data class for one Warden record. Holds the five fields picked from the db project's wardens table: id, first_name,
email, role, current_status. No validation, no printing, no HTTP. those belong to the service, menu, and api layers
respectively. Chapter notes call this kind of class an "anemic model" and that's intentional. */

package com.neonark.cli.model;

import com.neonark.cli.domain.Role;
import com.neonark.cli.domain.Status;

public class Warden {

    /* All fields private and final. Final because once a Warden is loaded from CSV or built from menu input, its values
    shouldn't drift mid-program. Update actions would build a new Warden, not mutate the old one. */
    private final int id; // server-assigned primary key, matches wardens.id
    private final String firstName; // matches wardens.first_name, required + non-blank
    private final String email; // matches wardens.email, required + globally unique
    private final Role role; // matches wardens.role_id, constrained to the five Role values
    private final Status currentStatus; // matches wardens.current_status_id, constrained to the three Status values

    /* Constructs a Warden with all fields set. No validation, caller passes garbage, Warden holds garbage. Service is
    where the rules live. CSV-loaded Wardens get their id from the file; new ones from the menu use 0 as a placeholder
    since the simulated server assigns the real id. */
    public Warden(int id, String firstName, String email, Role role, Status currentStatus) {
        this.id = id;
        this.firstName = firstName;
        this.email = email;
        this.role = role;
        this.currentStatus = currentStatus;
    }

    /* Getters. No setters, fields are final so values cant change after the Warden is built. Other layers (menu, service,
    api) use these to read the data they need without reaching into the fields directly. */

    public int getId() {
        return id; // server-assigned id
    }

    public String getFirstName() {
        return firstName; // the Warden's first name as stored in the db
    }

    public String getEmail() {
        return email; // contact email, also the unique identifier used for duplicate checks
    }

    public Role getRole() {
        return role; // job role enum value
    }

    public Status getCurrentStatus() {
        return currentStatus; // current employment status enum value
    }
}