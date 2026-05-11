/* WardenService.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Business logic layer. Enforces all domain rules: input validation, duplicate detection, and any conditions
that determine whether an action is permitted. Depends on the WardenAPI interface rather than a concrete implementation,
so the simulated client can be replaced with a real HTTP client without modifying this class. Contains no user I/O,
no networking, and no presentation logic, those responsibilities are isolated to the menu, API, and utility layers. */

package com.neonark.cli.service;

import com.neonark.cli.api.WardenAPI;
import com.neonark.cli.domain.Role;
import com.neonark.cli.domain.Status;
import com.neonark.cli.model.Warden;

import java.util.List;

public class WardenService {

    // API contract dependency, injected through the constructor (see Main.java composition root)
    private final WardenAPI api; // either a simulated or (later) real client, this class doesn't care which

    public WardenService(WardenAPI api) {
        this.api = api;
    }

    /* Returns all wardens for the View action. Pure delegate - no rules apply to read. */
    public List<Warden> listAllWardens() {
        return api.getAllWardens();
    }

    /* Validates and creates a new Warden. Throws IllegalArgumentException if any rule fails so the menu can catch it
    and re-prompt with a clear message. Throws DuplicateWardenException specifically for duplicate emails so the menu
    can show a different message for that case. */
    public Warden addWarden(String firstName, String email, Role role, Status status) {

        // Run each validation in turn. Each helper either passes silently or throws with a user-friendly message.
        validateFirstName(firstName);
        validateEmail(email);
        validateRole(role);
        validateStatus(status);
        ensureEmailNotTaken(email);

        // All rules passed. Build the Warden with a placeholder id (0) since the simulated server assigns the real one.
        Warden draft = new Warden(0, firstName.trim(), email.trim().toLowerCase(), role, status);

        // Hand off to the API client. It prints the simulated request and returns the "saved" warden with assigned id.
        return api.createWarden(draft);
    }

    // ---------- validation helpers ----------
    // Each helper does ONE check. Easier to read, easier to test, and if a rule changes only one method changes.

    /* First name has to be there and non-blank. Db column is NOT NULL so we mirror that here. */
    private void validateFirstName(String firstName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required and cannot be blank.");
        }
    }

    /* Email must exist and have at least an @ with text on both sides. Not a full RFC-5322 check, but enough to reject
    obvious garbage like "hello" or "@neonark.io". The real backend would do the strict check. */
    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required and cannot be blank.");
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        // valid means: an @ exists, somethings before it, and somethings after it
        if (atIndex <= 0 || atIndex == trimmed.length() - 1) {
            throw new IllegalArgumentException("Email must look like name@domain.tld -- got '" + email + "'.");
        }
    }

    /* Role has to be one of the defined enum values. Since the menu uses Role.fromInput() it'll already be null if the
    user typed nonsense, so this is the second line of defense. */
    private void validateRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required and must be one of: ADMIN, FIELD, RIFT, TRAINER, ASTRAL.");
        }
    }

    /* Same idea for status. */
    private void validateStatus(Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required and must be one of: Active, OnLeave, Terminated.");
        }
    }

    /* Mirror of the database UNIQUE(email) constraint. We pull the current list and check for a match not case sensitive.
    Real backend would also do this server-side, but checking here means we never even send a doomed POST. */
    private void ensureEmailNotTaken(String email) {
        String target = email.trim().toLowerCase(); // normalize for compare, db likely stores lowercased
        List<Warden> existing = api.getAllWardens();
        for (Warden w : existing) {
            if (w.getEmail() != null && w.getEmail().toLowerCase().equals(target)) {
                throw new DuplicateWardenException("A Warden with email '" + email + "' already exists (id " + w.getId() + ").");
            }
        }
    }
}