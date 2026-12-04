package com.azursky.opensky;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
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
    void climbingAircraftIsDetected() {
        List<Object> raw = rawAirFrance();
        raw.set(11, 5); // vertical rate: +5 m/s, climbing

        StateVector s = StateVector.fromRaw(raw);

        assertThat(s.isClimbing()).isTrue();
    }

    @Test
    void descendingAircraftIsNotClimbing() {
        List<Object> raw = rawAirFrance(); // vertical rate is already -4.2 m/s (descending)

        StateVector s = StateVector.fromRaw(raw);

        assertThat(s.isClimbing()).isFalse();
    }

    @Test
    void unknownVerticalRateIsNotClimbing() {
        List<Object> raw = rawAirFrance();
        raw.set(11, null);   // vertical rate unknown

        StateVector s = StateVector.fromRaw(raw);

        assertThat(s.isClimbing()).isFalse();
    }
    
    @Test
    void altitudeIsConvertedToFeet() {
        List<Object> raw = rawAirFrance(); // altitude is 1219.2 m

        StateVector s = StateVector.fromRaw(raw);

        assertThat((s.altitudeInFeet()).get()).isCloseTo(4000.0, within(0.1));
    }

    @Test
    void missingAltitudeGivesEmptyOptional() {
        List<Object> raw = rawAirFrance(); 
        raw.set(7, null);

        StateVector s = StateVector.fromRaw(raw);

        assertThat(s.altitudeInFeet()).isEmpty();
    }

    @Test
    void integerAltitudeIsConvertedToFeet() {
        List<Object> raw = rawAirFrance(); // integer instead of 1200.0
        raw.set(7, 1200);

        StateVector s = StateVector.fromRaw(raw);

        assertThat((s.altitudeInFeet()).get()).isCloseTo(3937.0, within(0.1));
    }

    @Test
    void blankCallsignBecomesNull() {
        List<Object> raw = rawAirFrance();
        raw.set(1, "        ");

        assertThat(StateVector.fromRaw(raw).callsign()).isNull();
    }
}
