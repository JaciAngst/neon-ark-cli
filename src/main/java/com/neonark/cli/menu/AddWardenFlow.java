/* AddWardenFlow.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Handles the Add New Warden interaction with the user. Asks for each field, re-prompts when input is invalid,
then passes the collected values to WardenService for validation and the simulated POST. This class only handles
prompts, the rules live in the service and the HTTP simulation lives in the API client.

Call chain: MainMenu -> AddWardenFlow -> WardenService -> WardenAPI */

package com.neonark.cli.menu;

import com.neonark.cli.domain.Role;
import com.neonark.cli.domain.Status;
import com.neonark.cli.model.Warden;
import com.neonark.cli.service.DuplicateWardenException;
import com.neonark.cli.service.WardenService;
import com.neonark.cli.utility.ConsoleInput;

public class AddWardenFlow {

    private final WardenService service; // does the rule checking and the simulated POST
    private final ConsoleInput input; // reads from the user

    public AddWardenFlow(WardenService service, ConsoleInput input) {
        this.service = service;
        this.input = input;
    }

    /* Runs the full add-warden interaction. Returns to caller cleanly whether the warden was added, the user gave up,
    or the action was canceled because of duplicates. Doesn't return anything. it just needs to know the flow finished. */
    public void run() {
        System.out.println();
        System.out.println("--- Add New Warden ---");
        System.out.println("Enter Warden details. Type 'cancel' at any prompt to abort.");
        System.out.println();

        // Each helper either returns a clean value or null if the user canceled. Returns early as soon as one is null.
        String firstName = promptFirstName();
        if (firstName == null) { return; }

        String email = promptEmail();
        if (email == null) { return; }

        Role role = promptRole();
        if (role == null) { return; }

        Status status = promptStatus();
        if (status == null) { return; }

        // All inputs collected. Hand to the service. Catch validation errors and duplicate errors separately so we can
        // print the right message for each.
        try {
            Warden saved = service.addWarden(firstName, email, role, status);
            System.out.println("SUCCESS: Warden added with id " + saved.getId() + ".");
            System.out.println();
        } catch (DuplicateWardenException e) {
            System.out.println("BLOCKED: " + e.getMessage());
            System.out.println("No request was sent to the server.");
            System.out.println();
        } catch (IllegalArgumentException e) {
            // Service-side validation failure that the prompt loops should have caught.
            System.out.println("BLOCKED: " + e.getMessage());
            System.out.println();
        }
    }

    // Prompts for first name, re-prompts until non-blank or user cancels. Returns null on cancel.
    private String promptFirstName() {
        while (true) {
            String value = input.readLine("First name: ");
            if (value.equalsIgnoreCase("cancel")) {
                System.out.println("Canceled.");
                return null;
            }
            if (value.isEmpty()) {
                System.out.println("  First name cannot be blank.");
                continue;
            }
            return value;
        }
    }

    // Prompts for email, basic shape check (something@something), re-prompts until valid or canceled.
    private String promptEmail() {
        while (true) {
            String value = input.readLine("Email: ");
            if (value.equalsIgnoreCase("cancel")) {
                System.out.println("Canceled.");
                return null;
            }
            if (value.isEmpty()) {
                System.out.println("  Email cannot be blank.");
                continue;
            }
            int atIndex = value.indexOf('@');
            if (atIndex <= 0 || atIndex == value.length() - 1) {
                System.out.println("  Email must look like name@domain.tld.");
                continue;
            }
            return value;
        }
    }

    /* Prompts for role, accepts input  (not case sensitive) via Role.fromInput. Lists the allowed values up front so the
    user isn't guessing. */
    private Role promptRole() {
        while (true) {
            String value = input.readLine("Role (ADMIN, FIELD, RIFT, TRAINER, ASTRAL): ");
            if (value.equalsIgnoreCase("cancel")) {
                System.out.println("Canceled.");
                return null;
            }
            Role role = Role.fromInput(value);
            if (role == null) {
                System.out.println("  '" + value + "' is not a valid role. Try again.");
                continue;
            }
            return role;
        }
    }

    /* Same idea for status. Uses the db labels (Active/OnLeave/Terminated) since that's what the user is most likely
    looking at if they have the data dictionary on hand. */
    private Status promptStatus() {
        while (true) {
            String value = input.readLine("Status (Active, OnLeave, Terminated): ");
            if (value.equalsIgnoreCase("cancel")) {
                System.out.println("Canceled.");
                return null;
            }
            Status status = Status.fromInput(value);
            if (status == null) {
                System.out.println("  '" + value + "' is not a valid status. Try again.");
                continue;
            }
            return status;
        }
    }
}