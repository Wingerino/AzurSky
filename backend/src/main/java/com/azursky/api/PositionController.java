package com.azursky.api;

import com.azursky.flight.AircraftPosition;
import com.azursky.flight.AircraftPositionRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    private final AircraftPositionRepository repository;

    public PositionController(AircraftPositionRepository repository) {
        this.repository = repository;
    }

    /** GET /api/positions/latest?minutes=15 — one point per aircraft, for the live map. */
    @GetMapping("/latest")
    public List<PositionDto> latest(@RequestParam(defaultValue = "15") int minutes) {
        Instant since = Instant.now().minus(Duration.ofMinutes(minutes));
        return repository.findLatestPerAircraftSince(since).stream()
                .map(PositionDto::from)
                .toList();
        // TODO: add ?airborneOnly=true to hide aircraft on the ground.
    }

    // TODO: GET /api/stats/last-hour -> { "uniqueAircraft": 42 } (new StatsController).

    /** What the API returns: we don't expose the JPA entity directly. */
    public record PositionDto(String icao24, String callsign, String originCountry,
                              double latitude, double longitude, Double altitude,
                              boolean onGround, Double velocity, Double heading,
                              Instant observedAt) {

        static PositionDto from(AircraftPosition p) {
            return new PositionDto(p.getIcao24(), p.getCallsign(), p.getOriginCountry(),
                    p.getLatitude(), p.getLongitude(), p.getBaroAltitude(),
                    p.isOnGround(), p.getVelocity(), p.getTrueTrack(), p.getObservedAt());
        }
    }
}
