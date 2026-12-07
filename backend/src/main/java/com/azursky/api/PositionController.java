package com.azursky.api;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.azursky.flight.AircraftPosition;
import com.azursky.flight.AircraftPositionRepository;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    private final AircraftPositionRepository repository;

    public PositionController(AircraftPositionRepository repository) {
        this.repository = repository;
    }

    /** GET /api/positions/latest?minutes=15&airborneOnly=true — one point per aircraft, for the live map. */
    @GetMapping("/latest")
    public List<PositionDto> latest(@RequestParam(defaultValue = "15") int minutes,
                                    @RequestParam(defaultValue = "false") boolean airborneOnly) {
        Instant since = Instant.now().minus(Duration.ofMinutes(minutes));
        return repository.findLatestPerAircraftSince(since).stream()
                .filter(p -> !airborneOnly || !p.isOnGround())
                .map(PositionDto::from)
                .toList();
    }

    /** GET /api/positions/{icao24}/track — all points of one aircraft in the last hour, oldest first. */
    @GetMapping("/{icao24}/track")
    public List<PositionDto> track(@PathVariable String icao24) {
        Instant since = Instant.now().minus(Duration.ofHours(1));
        return repository.findByIcao24AndObservedAtAfterOrderByObservedAtAsc(icao24, since).stream()
                .map(PositionDto::from)
                .toList();
    }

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
