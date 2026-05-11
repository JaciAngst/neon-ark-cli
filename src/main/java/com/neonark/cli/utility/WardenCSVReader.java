/* WardenCsvReader.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Reads wardens.csv and turns each row into a Warden. File is like a frozen snapshot of the db, class only reads and never
writes/appends/deletes. Bad rows get skipped with a warning instead of crashing the whole reader. */

package com.neonark.cli.utility;

import com.neonark.cli.domain.Role;
import com.neonark.cli.domain.Status;
import com.neonark.cli.model.Warden;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WardenCSVReader {

    // Path inside src/main/resources. Loading as a classpath resource (not a file path) so it works in IntelliJ AND
    // when packaged as a jar.
    private static final String CSV_RESOURCE_PATH = "/wardens.csv";

    // Number of fields per row. Matches the 5 headers: id, first_name, email, role, current_status.
    private static final int EXPECTED_FIELD_COUNT = 5;

    /* Reads the whole CSV and returns a list of Wardens. Header row gets skipped. Bad rows print a warning and get
    dropped, good rows still come back . one typo doesnt take down the whole list. */
    public List<Warden> readAll() {
        List<Warden> wardens = new ArrayList<>(); // accumulator for sucessfully parsed rows

        // try-with-resources auto-closes the stream/reader even if something throws partway through
        try (InputStream in = WardenCSVReader.class.getResourceAsStream(CSV_RESOURCE_PATH);
             BufferedReader reader = (in == null) ? null : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {

            if (reader == null) {
                // CSV missing from classpath, usually means it wasnt placed in resources/
                System.err.println("ERROR: wardens.csv not found on classpath at " + CSV_RESOURCE_PATH);
                return wardens; // return empty list rather than throw, menu can still show "no records"
            }

            String line;
            int lineNumber = 0; // tracks current line for error messages

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Skip header (line 1) and any blank lines
                if (lineNumber == 1 || line.trim().isEmpty()) {
                    continue;
                }

                Warden warden = parseRow(line, lineNumber);
                if (warden != null) {
                    wardens.add(warden);
                }
                // null means parseRow already printed the warning
            }

        } catch (IOException e) {
            // Filesystem-level failure, rare for classpath resource but possible
            System.err.println("ERROR reading wardens.csv: " + e.getMessage());
        }

        return wardens;
    }

    /* Turns one CSV line into a Warden, or returns null if the row is broken. Each failure prints a warning with the
    line number so a person reading the console can find the bad row. */
    private Warden parseRow(String line, int lineNumber) {
        String[] fields = line.split(","); // simple split, our CSV doesnt have commas inside fields

        if (fields.length != EXPECTED_FIELD_COUNT) {
            System.err.println("WARN: skipping line " + lineNumber + " (expected " + EXPECTED_FIELD_COUNT
                    + " fields, found " + fields.length + ")");
            return null;
        }

        // Trim each field to defend against stray spaces like "  RIFT"
        String idText = fields[0].trim();
        String firstName = fields[1].trim();
        String email = fields[2].trim();
        String roleText = fields[3].trim();
        String statusText = fields[4].trim();

        // Parse id. Catches garbage like "abc" or empty strings, skips the row instead of crashing.
        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            System.err.println("WARN: skipping line " + lineNumber + " (id '" + idText + "' is not a number)");
            return null;
        }

        // first_name and email are required/non-blank in the db, enforce same here
        if (firstName.isEmpty()) {
            System.err.println("WARN: skipping line " + lineNumber + " (first_name is blank)");
            return null;
        }
        if (email.isEmpty()) {
            System.err.println("WARN: skipping line " + lineNumber + " (email is blank)");
            return null;
        }

        // fromInput returns null when the text doesn't match any defined enum value
        Role role = Role.fromInput(roleText);
        if (role == null) {
            System.err.println("WARN: skipping line " + lineNumber + " (role '" + roleText + "' is not a valid Role)");
            return null;
        }

        Status status = Status.fromInput(statusText);
        if (status == null) {
            System.err.println("WARN: skipping line " + lineNumber + " (status '" + statusText + "' is not a valid Status)");
            return null;
        }

        return new Warden(id, firstName, email, role, status);
    }
}