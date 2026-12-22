package com.example.geo;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Service
public class GeoService {

    private final WebClient client = WebClient.builder()
            .baseUrl("https://nominatim.openstreetmap.org")
            .defaultHeader(HttpHeaders.USER_AGENT, "cloud-homework1/1.0 (student project)")
            .build();

    public CountryResponse lookup(double lat, double lon) {
        JsonNode body;
        try {
            body = client.get()
                    .uri(u -> u.path("/reverse")
                            .queryParam("lat", lat)
                            .queryParam("lon", lon)
                            .queryParam("format", "jsonv2")
                            .queryParam("zoom", 3)
                            .queryParam("addressdetails", 1)
                            .build())
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block(Duration.ofSeconds(10));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "External geocoding API failed: " + e.getMessage());
        }

        if (body == null || body.has("error")
                || body.path("address").path("country").isMissingNode()
                || body.path("address").path("country_code").isMissingNode()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "External API returned an unusable response");
        }

        return new CountryResponse(
                body.path("address").path("country").asText(),
                body.path("address").path("country_code").asText().toUpperCase());
    }
}