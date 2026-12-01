package com.azursky.opensky;

import java.util.List;

/**
 * Raw JSON from GET /states/all. OpenSky sends each aircraft as an array,
 * not an object, so we keep List&lt;Object&gt; here and convert it in {@link StateVector}.
 */
public record StatesResponse(long time, List<List<Object>> states) {

    public List<List<Object>> statesOrEmpty() {
        return states == null ? List.of() : states;
    }
}
