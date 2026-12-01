package com.azursky.opensky;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class StateVectorTest {

    /** Shaped like one entry of "states" in a real OpenSky response. */
    private static List<Object> rawAirFrance() {
        return Arrays.asList(
                "3946e2", "AFR7700 ", "France", 1764620000, 1764620001,
                7.2159, 43.6584, 1219.2, false, 82.5, 222.3, -4.2,
                null, 1250.0, "1000", false, 0);
    }

    @Test
    void parsesRawArray() {
        StateVector s = StateVector.fromRaw(rawAirFrance());

        assertThat(s.icao24()).isEqualTo("3946e2");
        assertThat(s.callsign()).isEqualTo("AFR7700");   // trailing spaces removed
        assertThat(s.latitude()).isEqualTo(43.6584);
        assertThat(s.longitude()).isEqualTo(7.2159);
        assertThat(s.onGround()).isFalse();
        assertThat(s.lastContact()).isEqualTo(Instant.ofEpochSecond(1764620001));
        assertThat(s.hasPosition()).isTrue();
    }

    @Test
    void aircraftWithoutPositionIsFlagged() {
        List<Object> raw = rawAirFrance();
        raw.set(5, null);
        raw.set(6, null);

        assertThat(StateVector.fromRaw(raw).hasPosition()).isFalse();
    }

    @Test
    void blankCallsignBecomesNull() {
        List<Object> raw = rawAirFrance();
        raw.set(1, "        ");

        assertThat(StateVector.fromRaw(raw).callsign()).isNull();
    }

    // TODO: add a test for an integer altitude (JSON may send 1200 instead of 1200.0).
}
