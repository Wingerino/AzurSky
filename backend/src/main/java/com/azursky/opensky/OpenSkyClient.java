package com.azursky.opensky;

import com.azursky.config.OpenSkyProperties;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Calls the OpenSky REST API. */
@Component
public class OpenSkyClient {

    private final OpenSkyProperties properties;
    private final OpenSkyTokenProvider tokenProvider;
    private final RestClient restClient;

    public OpenSkyClient(OpenSkyProperties properties,
                         OpenSkyTokenProvider tokenProvider,
                         RestClient.Builder builder) {
        this.properties = properties;
        this.tokenProvider = tokenProvider;
        this.restClient = builder.baseUrl(properties.baseUrl()).build();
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
                .body(StatesResponse.class);

        // TODO: on HTTP 429 OpenSky sends the header
        //  X-Rate-Limit-Retry-After-Seconds. Catch it and log how long to wait.

        if (response == null) {
            return List.of();
        }
        return response.statesOrEmpty().stream()
                .map(StateVector::fromRaw)
                .toList();
    }
}
