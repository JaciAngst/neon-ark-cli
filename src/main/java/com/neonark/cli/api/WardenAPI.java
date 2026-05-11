/* WardenAPI.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark CLI
Purpose: Interface that defines the methods for the Warden backend. Service layer depends on this, not on a concrete client,
so plugging in a real HTTP client later without rewriting. */

package com.neonark.cli.api;

import com.neonark.cli.model.Warden;

import java.util.List;

public interface WardenAPI {

    // Pretends to GET /api/wardens. Returns whatever the data source has.
    List<Warden> getAllWardens();

    // Pretends to POST /api/wardens. Returns the saved warden as if the server assigned an id and sent it back.
    Warden createWarden(Warden newWarden);
}