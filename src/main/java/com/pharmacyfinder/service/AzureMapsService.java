package com.pharmacyfinder.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacyfinder.dto.PharmacyStockDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class AzureMapsService {

    private static final Logger log = LoggerFactory.getLogger(AzureMapsService.class);

    private final String mapsKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AzureMapsService(@Value("${maps.key}") String mapsKey) {
        this.mapsKey = mapsKey;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .build();
        this.objectMapper = new ObjectMapper();
        log.info("Azure Maps routing is {}", mapsKey.isBlank() ? "off: using straight-line distances" : "on");
    }

    /**
     * Step 6: Rank pharmacies by driving distance and travel time from patient location.
     * Sorts the pharmacies list in-place from nearest to farthest.
     */
    public void rankPharmacies(Double patientLat, Double patientLon, List<PharmacyStockDto> pharmacies) {
        if (pharmacies == null || pharmacies.isEmpty() || patientLat == null || patientLon == null) {
            return;
        }

        for (PharmacyStockDto pharmacy : pharmacies) {
            if (pharmacy.getLat() == null || pharmacy.getLon() == null) {
                continue;
            }
            if (mapsKey.isBlank()) {
                applyGeometricFallback(patientLat, patientLon, pharmacy);
                continue;
            }
            try {
                // Call Azure Maps Route Directions REST API
                String url = String.format(Locale.US,
                        "https://atlas.microsoft.com/route/directions/json?api-version=1.0&subscription-key=%s&query=%.6f,%.6f:%.6f,%.6f",
                        mapsKey, patientLat, patientLon, pharmacy.getLat(), pharmacy.getLon());

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(4))
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode root = objectMapper.readTree(response.body());
                    JsonNode summary = root.path("routes").path(0).path("summary");
                    int lengthInMeters = summary.path("lengthInMeters").asInt();
                    int travelTimeInSeconds = summary.path("travelTimeInSeconds").asInt();

                    pharmacy.setDistanceMeters(lengthInMeters);
                    pharmacy.setTravelTimeSeconds(travelTimeInSeconds);
                } else {
                    log.warn("Azure Maps API responded with status {}: calculating geometric fallback", response.statusCode());
                    applyGeometricFallback(patientLat, patientLon, pharmacy);
                }
            } catch (Exception e) {
                log.warn("Azure Maps call failed for pharmacy {}: {}", pharmacy.getPharmacyName(), e.getMessage());
                applyGeometricFallback(patientLat, patientLon, pharmacy);
            }
        }

        // Sort pharmacies in Java by driving distance (nearest first)
        pharmacies.sort(Comparator.comparing(p -> p.getDistanceMeters() != null ? p.getDistanceMeters() : Integer.MAX_VALUE));
    }

    /**
     * Fallback: Haversine distance formula (in meters) + estimated 30 km/h urban speed
     */
    private void applyGeometricFallback(double lat1, double lon1, PharmacyStockDto pharmacy) {
        double lat2 = pharmacy.getLat();
        double lon2 = pharmacy.getLon();

        final int R = 6371000; // Radius of earth in meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        int distanceMeters = (int) Math.round(R * c);

        // Assume average urban speed in Rabat of 30 km/h (~8.33 m/s)
        int travelTimeSeconds = (int) Math.round(distanceMeters / 8.33);

        pharmacy.setDistanceMeters(distanceMeters);
        pharmacy.setTravelTimeSeconds(travelTimeSeconds);
    }
}
