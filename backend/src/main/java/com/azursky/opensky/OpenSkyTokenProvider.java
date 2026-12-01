package com.azursky.opensky;

import com.azursky.config.OpenSkyProperties;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Gets an OAuth2 access token from OpenSky (client credentials flow) and caches it
 * until shortly before it expires. Without credentials the app runs anonymously,
 * with a much lower daily limit.
 */
@Component
public class OpenSkyTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(OpenSkyTokenProvider.class);
    private static final long SAFETY_MARGIN_SECONDS = 60;

    private final OpenSkyProperties properties;
    private final RestClient restClient;

    private String cachedToken;
    private Instant expiresAt = Instant.EPOCH;

    public OpenSkyTokenProvider(OpenSkyProperties properties, RestClient.Builder builder) {
        this.properties = properties;
        this.restClient = builder.build();
        if (!properties.hasCredentials()) {
            log.warn("OpenSky credentials not set: running anonymously (400 credits/day)");
        }
    }

    public synchronized Optional<String> token() {
        if (!properties.hasCredentials()) {
            return Optional.empty();
        }
        if (cachedToken == null || Instant.now().isAfter(expiresAt)) {
            refresh();
        }
        return Optional.of(cachedToken);
    }

    @SuppressWarnings("unchecked")
    private void refresh() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());

        Map<String, Object> response = restClient.post()
                .uri(properties.authUrl())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("access_token") == null) {
            throw new IllegalStateException("OpenSky token response has no access_token");
        }
        cachedToken = (String) response.get("access_token");
        long expiresIn = ((Number) response.getOrDefault("expires_in", 1800)).longValue();
        expiresAt = Instant.now().plusSeconds(expiresIn - SAFETY_MARGIN_SECONDS);
        log.info("Got a new OpenSky token, valid for {} s", expiresIn);
    }
}
