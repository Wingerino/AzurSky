package com.azursky.opensky;

import java.time.Instant;
import java.util.List;

/**
 * One aircraft at one moment. Field positions follow the OpenSky docs:
 * https://openskynetwork.github.io/opensky-api/rest.html#response
 */
public record StateVector(
        String icao24,
        String callsign,
        String originCountry,
        Instant lastContact,
        Double longitude,
        Double latitude,
        Double baroAltitude,
        boolean onGround,
        Double velocity,
        Double trueTrack,
        Double verticalRate
) {

    public static StateVector fromRaw(List<Object> raw) {
        return new StateVector(
                (String) raw.get(0),
                trimOrNull((String) raw.get(1)),
                (String) raw.get(2),
                Instant.ofEpochSecond(((Number) raw.get(4)).longValue()),
                toDouble(raw.get(5)),
                toDouble(raw.get(6)),
                toDouble(raw.get(7)),
                Boolean.TRUE.equals(raw.get(8)),
                toDouble(raw.get(9)),
                toDouble(raw.get(10)),
                toDouble(raw.get(11))
        );
    }

    /** Some aircraft are received without a position; we can't put those on a map. */
    public boolean hasPosition() {
        return latitude != null && longitude != null;
    }

    private static Double toDouble(Object value) {
        return value == null ? null : ((Number) value).doubleValue();
    }

    private static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
