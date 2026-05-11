/* Main.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Entry point and composition root. Builds every object the program needs, wires them together, and starts the main menu.
After this method runs, no class news up its own dependencies. everything was passed in here. "dependency injection by hand" per course
notes*/

package com.neonark.cli;

import com.neonark.cli.api.SimulatedWardenAPIClient;
import com.neonark.cli.api.WardenAPI;
import com.neonark.cli.menu.AddWardenFlow;
import com.neonark.cli.menu.MainMenu;
import com.neonark.cli.menu.ViewWardensFlow;
import com.neonark.cli.service.WardenService;
import com.neonark.cli.utility.ConsoleInput;
import com.neonark.cli.utility.WardenCSVReader;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // --- Build the bottom of the dependency chain first ---
        // Objects that doesn't depend on anything else gets created up top, then work our way up.

        Scanner scanner = new Scanner(System.in); // single Scanner for the whole program, never closed (closing it would close System.in)
        ConsoleInput input = new ConsoleInput(scanner); // wraps the scanner so the menu doesnt deal with raw System.in
        WardenCSVReader csvReader = new WardenCSVReader(); // reads wardens.csv from the classpath

        // --- Build the API layer ---
        // WardenAPI is an interface, so the variable type is the interface. The actual object is the simulated client.
        // If a real HTTP client got written later, only this line would change.
        WardenAPI api = new SimulatedWardenAPIClient(csvReader);

        // --- Build the service layer ---
        WardenService service = new WardenService(api);

        // --- Build the flows that own their own conversations ---
        AddWardenFlow addWardenFlow = new AddWardenFlow(service, input);
        ViewWardensFlow viewWardensFlow = new ViewWardensFlow(service);

        // --- Build the menu ---
        MainMenu menu = new MainMenu(input, addWardenFlow, viewWardensFlow);

        // --- Run ---
        menu.run();
    }
}