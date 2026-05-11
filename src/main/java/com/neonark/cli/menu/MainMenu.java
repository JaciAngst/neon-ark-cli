/* MainMenu.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Top-level menu loop. Prints the main menu, reads a choice, routes to the right action, and returns here when it's done.
Two of the actions (Add, View) are fully implemented through their own flow classes. The rest are directional/simulated;
they print what they'd do, what inputs they'd need, what request they'd send, and what the result would look like. No
real network calls, no writes to the CSV. */

package com.neonark.cli.menu;

//import com.neonark.cli.service.WardenService;
import com.neonark.cli.utility.ConsoleInput;

public class MainMenu {

    // Dependencies passed in from Main.java composition root, no new inside this class for these.
   //private final WardenService service; // does the actual rule checking and simulated POST for Add
    private final ConsoleInput input; // reads from the user
    private final AddWardenFlow addWardenFlow; // owns the multistep Add Warden conversation
    private final ViewWardensFlow viewWardensFlow; // owns the table view of all wardens

    public MainMenu(ConsoleInput input,
                    AddWardenFlow addWardenFlow, ViewWardensFlow viewWardensFlow) {
        //this.service = service;
        this.input = input;
        this.addWardenFlow = addWardenFlow;
        this.viewWardensFlow = viewWardensFlow;
    }

    // Main loop. Runs until user picks Exit (option 6). Each iteration: print menu, read a number, route to handler.
    public void run() {
        printBanner();

        /* boolean running controls the main loop. Set to false when the user picks Exit so the loop ends cleanly instead of
        using break statements or System.exit() (both of which make the exit harder to trace). */
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = input.readInt("Select an option: ");

            // Route to the right handler. Flows (1, 2) live in their own classes since they have real logic. The rest are private
            // methods on this class since they're short and similar in shape.
            switch (choice) {
                case 1:
                    // collects input, validates, prints simulated POST
                    addWardenFlow.run();
                    break;
                case 2:
                    // reads CSV, prints table
                    viewWardensFlow.run();
                    break;
                case 3:
                    // Simulated - routes to a submenu of three update actions
                    updateWardenSubmenu();
                    break;
                case 4:
                    // Simulated - routes to a submenu of certification actions
                    manageCertificationsSubmenu();
                    break;
                case 5:
                    // Simulated - one action, no submenu
                    deactivateOrTerminateWarden();
                    break;
                case 6:
                    System.out.println();
                    System.out.println("Exiting Neon Ark Admin Console. Goodbye.");
                    running = false;
                    break;
                default:
                    System.out.println();
                    System.out.println("'" + choice + "' is not a valid option. Choose 1-6.");
                    System.out.println();
            }
        }
    }

    // ---------- menu printing ----------

    /* Prints the welcome banner once at program start. Separate from printMainMenu so the banner doesn't re-print on every
    loop iteration. */
    private void printBanner() {
        System.out.println("===========================================================");
        System.out.println("        NEON ARK -- ADMIN WARDEN ONBOARDING CONSOLE");
        System.out.println("===========================================================");
    }

    /* Prints the main menu options. Called at the top of every loop iteration so the user always sees the choices after
    each action completes. */
    private void printMainMenu() {
        System.out.println();
        System.out.println("[ MAIN MENU ]");
        System.out.println("-----------------------------------------------------------");
        System.out.println("1. Add New Warden");
        System.out.println("2. View Wardens");
        System.out.println("3. Update Warden");
        System.out.println("4. Manage Certifications");
        System.out.println("5. Deactivate / Terminate Warden");
        System.out.println("6. Exit");
        System.out.println();
    }

    // ---------- Update Warden submenu (option 3, simulated) ----------

    /* Submenu for the three update actions. Loops until the user picks Back, so they can do several updates in a row
    without going back to the main menu each time. */
    private void updateWardenSubmenu() {
        boolean inSubmenu = true;
        while (inSubmenu) {
            System.out.println();
            System.out.println("[ UPDATE WARDEN ]");
            System.out.println("-----------------------------------------------------------");
            System.out.println("1. Update Role");
            System.out.println("2. Update Status");
            System.out.println("3. Update Email");
            System.out.println("4. Back to Main Menu");
            System.out.println();
            int choice = input.readInt("Select an option: ");

            switch (choice) {
                case 1:
                    // Update a Warden's role - simulated PUT
                    simulateUpdateRole();
                    break;
                case 2:
                    // Update a Warden's employment status - simulated PUT, also writes to history db-side
                    simulateUpdateStatus();
                    break;
                case 3:
                    // Update a Warden's email - simulated PUT, re-checks UNIQUE constraint
                    simulateUpdateEmail();
                    break;
                case 4:
                    // User picked Back - flip the flag so the submenu while-loop ends, then control returns to the main menu
                    inSubmenu = false;
                    break;
                default:
                    // Anything except 1-4 (including the -1 sentinel from non-numeric input) comes here
                    System.out.println("'" + choice + "' is not a valid option. Choose 1-4.");
            }
        }
    }

    // Simulated - prints what an "update role" request would look like.
    private void simulateUpdateRole() {
        System.out.println();
        System.out.println("--- Update Role (simulated) ---");
        System.out.println("ACTION: Change a Warden's role to one of the approved values.");
        System.out.println("INPUTS REQUIRED: wardenId (int), newRole (ADMIN|FIELD|RIFT|TRAINER|ASTRAL)");
        System.out.println("VALIDATION: wardenId must exist; newRole must be a defined Role enum value.");
        System.out.println();
        System.out.println("WOULD SEND:  PUT   /api/wardens/{id}/role");
        System.out.println("BRIEF DESCRIPTION: Updates the role_id foreign key on the wardens row identified by {id}.");
        System.out.println("PAYLOAD (JSON)");
        System.out.println("{");
        System.out.println("  \"role\": \"FIELD\"");
        System.out.println("}");
        System.out.println();
        System.out.println("SIMULATED RESPONSE: 200 OK (role updated)");
        System.out.println();
    }

    // Simulated - prints what an "update status" request would look like.
    private void simulateUpdateStatus() {
        System.out.println();
        System.out.println("--- Update Status (simulated) ---");
        System.out.println("ACTION: Change a Warden's current employment status.");
        System.out.println("INPUTS REQUIRED: wardenId (int), newStatus (Active|OnLeave|Terminated)");
        System.out.println("VALIDATION: wardenId must exist; newStatus must be a defined Status value. Db-side, the");
        System.out.println("            previous status would also get logged to warden_status_history so we never lose");
        System.out.println("            the lifecycle record.");
        System.out.println();
        System.out.println("WOULD SEND:  PUT   /api/wardens/{id}/status");
        System.out.println("BRIEF DESCRIPTION: Updates current_status_id and inserts a row into warden_status_history.");
        System.out.println("PAYLOAD (JSON)");
        System.out.println("{");
        System.out.println("  \"status\": \"OnLeave\"");
        System.out.println("}");
        System.out.println();
        System.out.println("SIMULATED RESPONSE: 200 OK (status updated, history row created)");
        System.out.println();
    }

    // Simulated - prints what an "update email" request would look like.
    private void simulateUpdateEmail() {
        System.out.println();
        System.out.println("--- Update Email (simulated) ---");
        System.out.println("ACTION: Change a Warden's contact email.");
        System.out.println("INPUTS REQUIRED: wardenId (int), newEmail (string)");
        System.out.println("VALIDATION: wardenId must exist; newEmail must look like name@domain.tld; newEmail must not");
        System.out.println("            already be in use by another Warden (mirrors the UNIQUE constraint).");
        System.out.println();
        System.out.println("WOULD SEND:  PUT   /api/wardens/{id}/email");
        System.out.println("BRIEF DESCRIPTION: Updates the email column on the wardens row identified by {id}.");
        System.out.println("PAYLOAD (JSON)");
        System.out.println("{");
        System.out.println("  \"email\": \"new.address@neonark.io\"");
        System.out.println("}");
        System.out.println();
        System.out.println("SIMULATED RESPONSE: 200 OK (email updated)");
        System.out.println();
    }

    // ---------- Manage Certifications submenu (option 4, simulated) ----------

    /* Certifications submenu. Loops same as Update Warden so multiple cert ops are easy. */
    private void manageCertificationsSubmenu() {
        boolean inSubmenu = true;
        while (inSubmenu) {
            System.out.println();
            System.out.println("[ MANAGE CERTIFICATIONS ]");
            System.out.println("-----------------------------------------------------------");
            System.out.println("1. Add Certification to Warden");
            System.out.println("2. View Certifications for Warden");
            System.out.println("3. Back to Main Menu");
            System.out.println();
            int choice = input.readInt("Select an option: ");

            switch (choice) {
                case 1:
                    // Add a certification to a Warden - simulated POST
                    simulateAddCertification();
                    break;
                case 2:
                    // List all certifications for a Warden - simulated GET
                    simulateViewCertifications();
                    break;
                case 3:
                    // User picked Back - flip the flag so the submenu while-loop ends, then control returns to the main menu
                    inSubmenu = false;
                    break;
                default:
                    // Anything outside 1-3 (including the -1 sentinel from non-numeric input) comes here
                    System.out.println("'" + choice + "' is not a valid option. Choose 1-3.");
            }
        }
    }

    /* Simulated - prints what an "add certification" request would look like. Cert is linked to a Warden via
    the URL path (/wardens/{id}/certifications) so the relationship is explicit. */
    private void simulateAddCertification() {
        System.out.println();
        System.out.println("--- Add Certification (simulated) ---");
        System.out.println("ACTION: Create a new certification record and link it to an existing Warden.");
        System.out.println("INPUTS REQUIRED: wardenId (int), name (string), earnedDate (YYYY-MM-DD), expirationDate (YYYY-MM-DD, optional)");
        System.out.println("VALIDATION: wardenId must exist; name non-blank; dates must match YYYY-MM-DD; if expiration");
        System.out.println("            is provided it must be on or after earnedDate.");
        System.out.println();
        System.out.println("WOULD SEND:  POST  /api/wardens/{id}/certifications");
        System.out.println("BRIEF DESCRIPTION: Inserts a row into the certifications table with warden_id = {id}.");
        System.out.println("PAYLOAD (JSON)");
        System.out.println("{");
        System.out.println("  \"name\": \"Rift Safety Level 1\",");
        System.out.println("  \"earnedDate\": \"2026-02-03\",");
        System.out.println("  \"expirationDate\": \"2027-02-03\"");
        System.out.println("}");
        System.out.println();
        System.out.println("SIMULATED RESPONSE: 201 Created (certification linked to Warden)");
        System.out.println();
    }

    /* Simulated - prints what a "list this Warden's certifications" request would look like, plus example
    response data so the operator can see the shape of what they'd get back. */
    private void simulateViewCertifications() {
        System.out.println();
        System.out.println("--- View Certifications (simulated) ---");
        System.out.println("ACTION: Retrieve all certifications belonging to a given Warden.");
        System.out.println("INPUTS REQUIRED: wardenId (int)");
        System.out.println("VALIDATION: wardenId must exist.");
        System.out.println();
        System.out.println("WOULD SEND:  GET   /api/wardens/{id}/certifications");
        System.out.println("BRIEF DESCRIPTION: Reads all certifications.* rows where warden_id = {id}.");
        System.out.println();
        System.out.println("SIMULATED RESPONSE: 200 OK with array of certifications");
        System.out.println("[");
        System.out.println("  { \"id\": 5001, \"name\": \"Rift Safety Level 1\", \"earnedDate\": \"2026-02-03\", \"expirationDate\": \"2027-02-03\" },");
        System.out.println("  { \"id\": 5002, \"name\": \"Field Triage\",        \"earnedDate\": \"2025-11-14\", \"expirationDate\": null }");
        System.out.println("]");
        System.out.println();
    }

    // ---------- Deactivate / Terminate (option 5, simulated) ----------

    /* Simulated - prints what a "terminate Warden" request would look like. Soft change: row stays, status moves
    to Terminated, history table gets a row. */
    private void deactivateOrTerminateWarden() {
        System.out.println();
        System.out.println("--- Deactivate / Terminate Warden (simulated) ---");
        System.out.println("ACTION: Move a Warden's current_status to Terminated. The row is NOT deleted -- the db");
        System.out.println("        keeps the history so audits stay possible.");
        System.out.println("INPUTS REQUIRED: wardenId (int), confirmation (Y/N)");
        System.out.println("VALIDATION: wardenId must exist; confirmation must be Y for the request to be sent.");
        System.out.println();
        System.out.println("WOULD SEND:  PUT   /api/wardens/{id}/status");
        System.out.println("BRIEF DESCRIPTION: Sets current_status_id to Terminated and inserts a warden_status_history row.");
        System.out.println("PAYLOAD (JSON)");
        System.out.println("{");
        System.out.println("  \"status\": \"Terminated\"");
        System.out.println("}");
        System.out.println();
        System.out.println("SIMULATED RESPONSE: 200 OK (status updated to Terminated, history row created)");
        System.out.println();
    }
}