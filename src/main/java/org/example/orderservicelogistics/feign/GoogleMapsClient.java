package org.example.orderservicelogistics.feign;

import org.example.orderservicelogistics.dto.response.DistanceCovered;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "google-maps", url = "https://maps.googleapis.com/maps/api/distancematrix/json")
public interface GoogleMapsClient {
    @GetMapping()
    DistanceCovered getDistance(  @RequestParam("origins") String origins,
                                  @RequestParam("destinations") String destinations,
                                  @RequestParam("key") String apiKey);
}
