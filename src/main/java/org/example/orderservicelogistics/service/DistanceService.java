package org.example.orderservicelogistics.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservicelogistics.dto.response.DistanceCovered;
import org.example.orderservicelogistics.feign.GoogleMapsClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j
@RequiredArgsConstructor
public class DistanceService {
    private final GoogleMapsClient googleMapsClient;

    @Value("${google.maps.api.key}")
      private String apiKey;

    public double getDistanceKm(String origin, String destination) {

        DistanceCovered response = googleMapsClient.getDistance(origin, destination, apiKey);

        if (response == null) {
            throw new RuntimeException("No response from API");
        }

        if (!"OK".equals(response.getStatus())) {
            throw new RuntimeException("API failed: " + response.getStatus() + " | " + response.getError_message());
        }

        var element = response.getRows().getFirst().getElements().getFirst();

//        element.getDuration().getValue();

        return element.getDistance().getValue() / 1000.0; // meters → km
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
    }