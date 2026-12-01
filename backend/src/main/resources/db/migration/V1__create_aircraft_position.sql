CREATE TABLE aircraft_position (
    id              BIGSERIAL PRIMARY KEY,
    icao24          VARCHAR(6)       NOT NULL,
    callsign        VARCHAR(16),
    origin_country  VARCHAR(64),
    latitude        DOUBLE PRECISION NOT NULL,
    longitude       DOUBLE PRECISION NOT NULL,
    baro_altitude   DOUBLE PRECISION,
    on_ground       BOOLEAN          NOT NULL,
    velocity        DOUBLE PRECISION,
    true_track      DOUBLE PRECISION,
    vertical_rate   DOUBLE PRECISION,
    observed_at     TIMESTAMPTZ      NOT NULL
);

CREATE INDEX idx_position_aircraft_time ON aircraft_position (icao24, observed_at DESC);
CREATE INDEX idx_position_time ON aircraft_position (observed_at);
