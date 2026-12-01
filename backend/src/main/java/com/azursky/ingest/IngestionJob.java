package com.azursky.ingest;

import com.azursky.flight.AircraftPosition;
import com.azursky.flight.AircraftPositionRepository;
import com.azursky.opensky.OpenSkyClient;
import com.azursky.opensky.StateVector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Every N minutes: ask OpenSky who is in the sky over Nice and store it.
 * The interval is "azursky.ingest.interval" in application.yml — mind your daily API credits.
 */
@Component
@ConditionalOnProperty(name = "azursky.ingest.enabled", havingValue = "true", matchIfMissing = true)
public class IngestionJob {

    private static final Logger log = LoggerFactory.getLogger(IngestionJob.class);

    private final OpenSkyClient openSkyClient;
    private final AircraftPositionRepository repository;

    public IngestionJob(OpenSkyClient openSkyClient, AircraftPositionRepository repository) {
        this.openSkyClient = openSkyClient;
        this.repository = repository;
    }

    @Scheduled(initialDelayString = "PT5S", fixedDelayString = "${azursky.ingest.interval}")
    public void ingest() {
        try {
            var positions = openSkyClient.fetchCurrentStates().stream()
                    .filter(StateVector::hasPosition)
                    .map(AircraftPosition::from)
                    .toList();
            repository.saveAll(positions);
            log.info("Stored {} aircraft positions", positions.size());
        } catch (Exception e) {
            // One failed call must not stop the next ones.
            log.warn("Ingestion failed: {}", e.getMessage());
        }
    }
}
