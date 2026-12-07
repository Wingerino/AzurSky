package com.azursky.flight;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AircraftPositionRepository extends JpaRepository<AircraftPosition, Long> {
    /** Latest known position of every aircraft seen since the given moment (PostgreSQL DISTINCT ON). */
    @Query(value = """
            SELECT DISTINCT ON (icao24) *
            FROM aircraft_position
            WHERE observed_at >= :since
            ORDER BY icao24, observed_at DESC
            """, nativeQuery = true)
    List<AircraftPosition> findLatestPerAircraftSince(@Param("since") Instant since);

    /** Number of distinct aircraft seen since the given moment. */
    @Query(value = """
            SELECT COUNT(DISTINCT icao24) AS uniqueAircraft
            FROM aircraft_position
            WHERE observed_at >= :since
            """, nativeQuery = true)
    long countDistinctAircraftSince(@Param("since") Instant since);

    /** All positions of one aircraft since the given moment, oldest first. */
    List<AircraftPosition> findByIcao24AndObservedAtAfterOrderByObservedAtAsc(String icao24, Instant since);
}
