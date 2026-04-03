package org.example.orderservicelogistics.job;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservicelogistics.dto.response.OrderResponse;
import org.example.orderservicelogistics.dto.response.CargoShipmentResponse;
import org.example.orderservicelogistics.dto.response.CargoStorageResponse;
import org.example.orderservicelogistics.feign.CarrierFeign;
import org.example.orderservicelogistics.feign.InventoryFeign;
import org.example.orderservicelogistics.service.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@RequiredArgsConstructor
@Component
@Slf4j
public class PendingOrderJob {

    private final CarrierFeign carrierFeign;

    private final OrderService orderService;

    private final InventoryFeign inventoryFeign;

    @Value("${job.is-active}")
    private boolean jobIsActive;

    @Scheduled(fixedRate = 50000)
    public void confirmOrder(){

    try{
        if(!jobIsActive) {
            log.info("Job is not active");
            return;}

        log.info("Confirmation of order job is started");

        List<OrderResponse> orderResponses = orderService.getDraftOrders()
                .stream()
                .map(order -> OrderResponse.builder()
                    .orderId(order.getId())
                    .length(order.getCargoDetails().getLength())
                    .weight(order.getCargoDetails().getWeight())
                    .height(order.getCargoDetails().getHeight())
                    .width(order.getCargoDetails().getWidth())
                    .build())
                .toList();

        if(orderResponses.isEmpty()) {
            log.info("There is not an order");
            return;}

        var warehouseAssignedOrders = getInventoryResponse(orderResponses);

        if(warehouseAssignedOrders.isEmpty()) {
            log.info("There is not available space for orders");
        return;}

        var carrierReadyOrders = warehouseAssignedOrders.stream()
                .map(order-> OrderResponse.builder()
                        .orderId(order.getOrderId())
                        .height(order.getHeight())
                        .width(order.getWidth())
                        .length(order.getLength())
                        .weight(order.getWeight())
                        .build())
                .toList();

        orderService.assignOrdersToWarehouse(warehouseAssignedOrders);

        log.info("Data is going to carrier");

        List<CargoShipmentResponse> carrierResponse = getCarrierResponse(carrierReadyOrders);

        List<String> successfulOrderIds = carrierResponse.stream()
                .map(CargoShipmentResponse::getOrderId)
                .toList();

        orderService.assignVehicleToDraftOrders(carrierResponse);

        List<String> releaseOrderFromWarehouse = carrierReadyOrders.stream()
                .map(OrderResponse::getOrderId)
                .filter(id -> !successfulOrderIds.contains(id))
                .toList();

        log.info("Data is going to release the space from inventory");

        releaseWarehouse(releaseOrderFromWarehouse);

        log.info("Job is completed. {} number of orders is confirmed", successfulOrderIds.size());
    }

    catch (FeignException e) {log.error("Feign error call failed: {}", e.getMessage());}

    }

    private List<CargoStorageResponse> getInventoryResponse(List<OrderResponse> orderResponses){
        return inventoryFeign.assignBulkOrders(orderResponses);
    }

    private List<CargoShipmentResponse> getCarrierResponse(List<OrderResponse> orderResponses){
        return carrierFeign.findFreeVehicle(orderResponses);
    }

    private void releaseWarehouse(List<String> orderIds){

        if (orderIds.isEmpty()) {
            log.info("No orders to release from warehouse");
            return;
        }

        inventoryFeign.releaseBulkOrders(orderIds);

        orderService.unassignOrdersFromWarehouse(orderIds);
    }
}
