/* SimulatedWardenAPIClient.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Simulated HTTP client. No actual network calls. Reads from the CSV when GET is requested, prints the simulated
request + payload + response when "POST" is requested. Shows what a real client would send. */

package com.neonark.cli.api;

import com.neonark.cli.model.Warden;
import com.neonark.cli.utility.WardenCSVReader;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class SimulatedWardenAPIClient implements WardenAPI {

    // CSV reader is the data source for simulated reads.
    private final WardenCSVReader csvReader; // reads wardens.csv when getAllWardens is called

    // Fake next id the simulated server would assign. Starts above the CSV's max id (1020) so new wardens don't collide.
    // AtomicInteger so even though we're single-threaded, incrementing reads cleanly in one step.
    private final AtomicInteger nextId = new AtomicInteger(2001); // first new warden gets 2001, then 2002, etc.

    public SimulatedWardenAPIClient(WardenCSVReader csvReader) {
        this.csvReader = csvReader;
    }

    // GET /api/wardens. Delegates to the CSV reader. Real client would do an HTTP GET, parse JSON, return the list.
    @Override
    public List<Warden> getAllWardens() {
        // No simulated request banner here. the View action uses this directly and doesn't need the print.
        // If banner is needed, uncomment the line below.
        // System.out.println("WOULD SEND:  GET   /api/wardens");
        return csvReader.readAll();
    }

    /* POST /api/wardens. Prints the request banner, the payload, and a simulated success response. Returns a new Warden
    object as if the server had assigned an id and echoed it back. Nothing persists. */
    @Override
    public Warden createWarden(Warden newWarden) {
        // Server would assign the id. We mimic that by grabbing the next fake id and building a new Warden with it.
        int assignedId = nextId.getAndIncrement();
        Warden saved = new Warden(
                assignedId,
                newWarden.getFirstName(),
                newWarden.getEmail(),
                newWarden.getRole(),
                newWarden.getCurrentStatus()
        );

        // Print the simulated outbound request.
        System.out.println();
        System.out.println("WOULD SEND:  POST  /api/wardens");
        System.out.println("BRIEF DESCRIPTION: Create a new Warden record. Server assigns the id and returns the created Warden.");
        System.out.println("PAYLOAD (JSON)");
        System.out.println("{");
        System.out.println("  \"first_name\": \"" + newWarden.getFirstName() + "\",");
        System.out.println("  \"email\": \"" + newWarden.getEmail() + "\",");
        System.out.println("  \"role\": \"" + newWarden.getRole().name() + "\",");
        System.out.println("  \"current_status\": \"" + newWarden.getCurrentStatus().toLabel() + "\"");
        System.out.println("}");
        System.out.println();

        // Simulated response.
        System.out.println("SIMULATED RESPONSE: 201 Created");
        System.out.println("Server assigned id: " + assignedId);
        System.out.println();

        return saved;
    }
}