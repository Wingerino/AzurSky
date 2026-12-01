package com.azursky.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings under "azursky.opensky" in application.yml.
 * Spring binds these values to the record at startup.
 */
@ConfigurationProperties(prefix = "azursky.opensky")
public record OpenSkyProperties(
        String baseUrl,
        String authUrl,
        String clientId,
        String clientSecret,
        BoundingBox boundingBox
) {

    /** Geographic area to watch. Under 25 square degrees, one request costs 1 API credit. */
    public record BoundingBox(double lamin, double lomin, double lamax, double lomax) {
    }

    public boolean hasCredentials() {
        return clientId != null && !clientId.isBlank()
                && clientSecret != null && !clientSecret.isBlank();
    }
}
