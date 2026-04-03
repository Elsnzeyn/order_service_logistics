package org.example.orderservicelogistics.service;

import org.example.orderservicelogistics.dto.request.CancelOrderRequest;
import org.example.orderservicelogistics.dto.request.CreateOrderRequest;
import org.example.orderservicelogistics.dto.response.CargoShipmentResponse;
import org.example.orderservicelogistics.dto.response.CargoStorageResponse;
import org.example.orderservicelogistics.model.Order;

import java.util.List;

public interface OrderService {
    String createOrder(String userId, String clientEmail, CreateOrderRequest request);

    List<Order> getDraftOrders();

    void assignVehicleToDraftOrders(List<CargoShipmentResponse> successfulOrderIds);

    Order getOrderById(String id);

    List<Order> getAllOrdersByIds(List<String> ids);

    void assignOrdersToWarehouse(List<CargoStorageResponse> cargoStorageResponses);

    void unassignOrdersFromWarehouse(List<String> orderIds);

    boolean deleteOrder(String userId, CancelOrderRequest orderRequest);
}
