package org.example.orderservicelogistics.feign;

import org.example.orderservicelogistics.dto.response.OrderResponse;
import org.example.orderservicelogistics.dto.response.CargoShipmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient (name = "carrier-service",
        url = "http://localhost:8086/api/v1/carriers/vehicles/available")
public interface CarrierFeign {

    @PostMapping()
    List<CargoShipmentResponse> findFreeVehicle(@RequestBody List<OrderResponse> request);
}
