package com.azursky.api;

import java.time.Duration;
import java.time.Instant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.azursky.flight.AircraftPositionRepository;


@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final AircraftPositionRepository repository;

    public StatsController(AircraftPositionRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/last-hour")
    public StatsDto lastHour() {
        Instant since = Instant.now().minus(Duration.ofHours(1));
        long count = repository.countDistinctAircraftSince(since);
        return new StatsDto(count);
    }

    public record StatsDto(long uniqueAircraft) { }
}
