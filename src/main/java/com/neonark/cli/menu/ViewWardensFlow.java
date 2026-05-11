/* ViewWardensFlow.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Owns the conversation for "View All Wardens". Asks the service for the list and prints it as a table. Headers exactly
match the wardens table column names from the database project so the operator sees the same field names theyd see in
the db itself. */

package com.neonark.cli.menu;

import com.neonark.cli.model.Warden;
import com.neonark.cli.service.WardenService;

import java.util.List;

public class ViewWardensFlow {

    private final WardenService service; // pulls the data, doesnt know or care its from a CSV

    public ViewWardensFlow(WardenService service) {
        this.service = service;
    }

    /* Runs the view. Prints headers, one row per warden, then a count line. If theres nothing to show prints a friendly
    message instead of a blank table. */
    public void run() {
        System.out.println();
        System.out.println("--- View All Wardens ---");

        List<Warden> wardens = service.listAllWardens();

        if (wardens.isEmpty()) {
            System.out.println("No Wardens found.");
            System.out.println();
            return;
        }

        /* Format string defines the column widths. %-6s = left-justified string in 6 chars. Same widths used for both
        the header and every row so columns line up. id is right-justified (no - sign) since numbers read better that way. */
        String format = "%6s  %-14s  %-32s  %-9s  %-12s%n";

        /* Header row uses the actual db column names. Operators looking at this should be able to map straight back to
        the wardens table without translation. */
        System.out.println();
        System.out.printf(format, "id", "first_name", "email", "role", "current_status");
        System.out.printf(format, "----", "----------", "-----", "----", "--------------");

        // One row per warden. Status uses toLabel() so it shows "OnLeave" instead of the enum-style "ON_LEAVE".
        for (Warden w : wardens) {
            System.out.printf(format,
                    w.getId(),
                    w.getFirstName(),
                    w.getEmail(),
                    w.getRole().name(),
                    w.getCurrentStatus().toLabel());
        }

        System.out.println();
        System.out.println("Total: " + wardens.size() + " Warden(s)");
        System.out.println();
    }
}