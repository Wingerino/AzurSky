package com.azursky.flight;

import com.azursky.opensky.StateVector;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** One stored observation of one aircraft. Table is created by Flyway (V1__...sql). */
@Entity
@Table(name = "aircraft_position")
public class AircraftPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String icao24;
    private String callsign;
    private String originCountry;
    @Column(nullable = false)
    private double latitude;
    @Column(nullable = false)
    private double longitude;
    private Double baroAltitude;
    @Column(nullable = false)
    private boolean onGround;
    private Double velocity;
    private Double trueTrack;
    private Double verticalRate;
    @Column(nullable = false)
    private Instant observedAt;

    protected AircraftPosition() {
        // for JPA
    }

    public static AircraftPosition from(StateVector s) {
        var p = new AircraftPosition();
        p.icao24 = s.icao24();
        p.callsign = s.callsign();
        p.originCountry = s.originCountry();
        p.latitude = s.latitude();
        p.longitude = s.longitude();
        p.baroAltitude = s.baroAltitude();
        p.onGround = s.onGround();
        p.velocity = s.velocity();
        p.trueTrack = s.trueTrack();
        p.verticalRate = s.verticalRate();
        p.observedAt = s.lastContact();
        return p;
    }

    public Long getId() { return id; }
    public String getIcao24() { return icao24; }
    public String getCallsign() { return callsign; }
    public String getOriginCountry() { return originCountry; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public Double getBaroAltitude() { return baroAltitude; }
    public boolean isOnGround() { return onGround; }
    public Double getVelocity() { return velocity; }
    public Double getTrueTrack() { return trueTrack; }
    public Double getVerticalRate() { return verticalRate; }
    public Instant getObservedAt() { return observedAt; }
}
