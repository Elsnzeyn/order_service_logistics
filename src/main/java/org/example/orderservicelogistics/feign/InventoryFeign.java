package org.example.orderservicelogistics.feign;

import org.example.orderservicelogistics.dto.response.OrderResponse;
import org.example.orderservicelogistics.dto.response.CargoStorageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "inventory-service", url = "http://localhost:8087/api/v1/inventory")
public interface InventoryFeign {

    @PostMapping("/reservation")
    List<CargoStorageResponse> assignBulkOrders(@RequestBody List<OrderResponse> body);

    @DeleteMapping("/release-bulk-order")
    String releaseBulkOrders(@RequestBody List<String> orderIds);

    @DeleteMapping("/release-order/{orderId}")
    String releaseOrder(@PathVariable("orderId") String orderId);
}
