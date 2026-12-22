package com.example.geo;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class GeoController {

    private final GeoService service;

    public GeoController(GeoService service) {
        this.service = service;
    }

    @GetMapping("/country")
    public CountryResponse country(@RequestParam(required = false) String lat,
                                   @RequestParam(required = false) String lon) {
        double latitude = parse(lat, "lat", -90, 90);
        double longitude = parse(lon, "lon", -180, 180);
        return service.lookup(latitude, longitude);
    }

    private double parse(String value, String name, double min, double max) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing parameter: " + name);
        }
        double d;
        try {
            d = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid number for " + name);
        }
        if (Double.isNaN(d) || Double.isInfinite(d) || d < min || d > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    name + " must be between " + min + " and " + max);
        }
        return d;
    }
}