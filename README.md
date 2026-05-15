# Neon Ark Front-End Boundary Console

A Java command-line client that simulates the front-end for the Neon Ark Warden Management system. The console mirrors how a real client would behave at the boundary between user input and a server API, without connecting to a real backend or database.

## Author

Jacquelynn Angst  
Modern Programming

## Overview

This CLI lets an administrator manage Warden records through a menu-driven interface. Two actions are fully implemented end-to-end (Add New Warden, View All Wardens); the remaining actions are directional simulations that print the inputs they would collect, the validation they would run, the HTTP request they would send, and the response they would expect.

No data is persisted. The Warden list is loaded from a read-only CSV file that represents a frozen snapshot of the database.

## Requirements

- Java 17 or higher (project was built and tested with Java 26)
- Maven (any recent version)
- An IDE like IntelliJ IDEA, or a terminal with Maven on the PATH

## How to Run

### Option 1: From IntelliJ IDEA

1. Open the project folder in IntelliJ
2. Wait for Maven to finish indexing dependencies
3. Open `src/main/java/com/neonark/cli/Main.java`
4. Click the green play button next to the `main` method, or right-click the file and choose **Run 'Main.main()'**

### Option 2: From the command line

From the project root:

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.neonark.cli.Main"
```

Or compile and run directly:

```bash
mvn clean package
java -cp target/classes com.neonark.cli.Main
```

## Using the Console

When the program starts you will see the main menu:


    [ MAIN MENU ]
    ---------------------------------------------------------
    1. Add New Warden
    2. View Wardens
    3. Update Warden
    4. Manage Certifications
    5. Deactivate / Terminate Warden
    6. Exit

Type the number of the option you want and press Enter.

### Add New Warden (fully implemented)

Prompts for first name, email, role, and status one field at a time. Each input is validated, and invalid input re-prompts with a clear message. Duplicate emails are rejected before any request is sent. On success the console prints the simulated HTTP POST request, payload, and server response.

You can type `cancel` at any prompt to abort the action and return to the main menu.

### View Wardens (fully implemented)

Reads `src/main/resources/wardens.csv` and prints all 20 Wardens as a table. Column headers match the field names from the `wardens` table in the database project.

### Update Warden, Manage Certifications, Deactivate / Terminate Warden (simulated)

Each option prints what it would do, what inputs it would collect, what validation would occur, what HTTP request would be sent, and what response the server would return. No state is modified.

## Project Structure

    src/main/
      java/com/neonark/cli/
        Main.java                       -- Entry point, composition root
        api/
          WardenAPI.java                -- Interface defining the API contract
          SimulatedWardenAPIClient.java -- Simulated implementation
        domain/
          Role.java                     -- Allowed role enum values
          Status.java                   -- Allowed status enum values
        menu/
          MainMenu.java                 -- Top-level menu loop and simulated actions
          AddWardenFlow.java            -- Add Warden conversation
          ViewWardensFlow.java          -- Table view of all Wardens
        model/
          Warden.java                   -- Plain data class
        service/
          WardenService.java            -- Business logic and validation
          DuplicateWardenException.java
        utility/
          ConsoleInput.java             -- Scanner wrapper
          WardenCSVReader.java          -- Read-only CSV loader
      resources/
        wardens.csv                     -- 20 seed Warden records (read-only)

## Design Notes

The project follows the layered architecture pattern described in the course readings on modularity, cohesion, and separation of concerns. Each layer has a single responsibility:

- **Menu layer** handles user I/O only
- **Service layer** enforces all domain rules and validation
- **API layer** owns the simulated network calls
- **Model and domain layers** are pure data structures

The service depends on the `WardenAPI` interface rather than the concrete simulated client, which means a real HTTP client could replace the simulated one by changing a single line in `Main.java`. No other code would need to change.

The CSV file is treated as a frozen snapshot of authoritative data and is never written to by the program.

## AI Acknowledgement

This project was developed with assistance from Claude (Anthropic). AI was used as a learning partner and coding aid throughout the build, including helping with architectural decisions, explaining course concepts, drafting code, and writing documentation.
