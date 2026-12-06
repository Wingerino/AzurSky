package com.azursky.opensky;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.azursky.config.OpenSkyProperties;


/** Calls the OpenSky REST API. */
@Component
public class OpenSkyClient {
    private static final Logger log = LoggerFactory.getLogger(OpenSkyClient.class);

    private final OpenSkyProperties properties;
    private final OpenSkyTokenProvider tokenProvider;
    private final RestClient restClient;

    public OpenSkyClient(OpenSkyProperties properties,
                         OpenSkyTokenProvider tokenProvider) {
        this.properties = properties;
        this.tokenProvider = tokenProvider;
        this.restClient = RestClient.builder().baseUrl(properties.baseUrl()).build();
    }

    /** All aircraft currently inside the configured bounding box. */
    public List<StateVector> fetchCurrentStates() {
        var box = properties.boundingBox();

        StatesResponse response = restClient.get()
                .uri(uri -> uri.path("/states/all")
                        .queryParam("lamin", box.lamin())
                        .queryParam("lomin", box.lomin())
                        .queryParam("lamax", box.lamax())
                        .queryParam("lomax", box.lomax())
                        .build())
                .headers(headers -> tokenProvider.token().ifPresent(headers::setBearerAuth))
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.TOO_MANY_REQUESTS),
                    (req, res) -> {
                        String retryAfter = res.getHeaders().getFirst("X-Rate-Limit-Retry-After-Seconds");
                        log.warn("OpenSky rate limit reached, retry in {} s", retryAfter);
                        throw new IllegalStateException("OpenSky rate limit reached");
                    }
                )
                .body(StatesResponse.class);

        if (response == null) {
            return List.of();
        }
        return response.statesOrEmpty().stream()
                .map(StateVector::fromRaw)
                .toList();
    }
}
