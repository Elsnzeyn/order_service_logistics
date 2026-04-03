package org.example.orderservicelogistics.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservicelogistics.dto.request.CancelOrderRequest;
import org.example.orderservicelogistics.dto.request.CreateOrderRequest;
import org.example.orderservicelogistics.dto.response.CargoShipmentResponse;
import org.example.orderservicelogistics.dto.response.CargoStorageResponse;
import org.example.orderservicelogistics.dto.response.ExpectedTimeResponse;
import org.example.orderservicelogistics.enums.OrderState;
import org.example.orderservicelogistics.enums.PriorityLevel;
import org.example.orderservicelogistics.event.OrderCancelledEvent;
import org.example.orderservicelogistics.event.OrderConfirmedEvent;
import org.example.orderservicelogistics.exception.NotFoundException;
import org.example.orderservicelogistics.exception.PermissionDeniedException;
import org.example.orderservicelogistics.model.Order;
import org.example.orderservicelogistics.producer.KafkaProducer;
import org.example.orderservicelogistics.repository.OrderRepository;
import org.example.orderservicelogistics.service.DistanceService;
import org.example.orderservicelogistics.service.OrderService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    private final KafkaProducer kafkaProducer;

    private final DistanceService distanceService;

    @Override
    public String createOrder(String clientId, String clientEmail,CreateOrderRequest request){

        Order order = Order.builder()
                .clientId(clientId)
                .clientEmail(clientEmail)
                        .orderState(OrderState.DRAFT)
                            .distance(distanceService.getDistanceKm(request.getOrigin(), request.getDestination()))
                            .assignedAt(LocalDateTime.now())
                                .cargoDetails(request.getCargoDetails())
                                        .origin(request.getOrigin())
                                                .destination(request.getDestination())
                                                        .priorityLevel(PriorityLevel.valueOf(request.getPriorityLevel())).build();
        orderRepository.save(order);

        return String.format("Order is created, destination is %s", order.getDestination());
    }

    @Override
    public void assignOrdersToWarehouse(List<CargoStorageResponse> cargoStorageResponses){
        List<Order> orders = new ArrayList<>();

        cargoStorageResponses.forEach(response -> {
            var order = getOrderById(response.getOrderId());
            order.setWareHouseId(response.getWareHouseId());

        orders.add(order);});

        orderRepository.saveAll(orders);
    }

    @Override
    public void unassignOrdersFromWarehouse(List<String> orderIds){

        List<Order> orders = orderRepository.findAllById(orderIds);
        List<Order> updated = new ArrayList<>();

        orders.forEach(order ->{order.setWareHouseId(null);
        updated.add(order);});
        orderRepository.saveAll(updated);
    }

    @Transactional
    @Override
    public void assignVehicleToDraftOrders(List<CargoShipmentResponse> successfulOrders){

        if(successfulOrders.isEmpty()) {
            log.info("Successful orders box is empty");
            return;}

        List<Order> assignedOrders = successfulOrders.stream().map(response -> {

                var order = orderRepository.findById(response.getOrderId()).orElseThrow(() -> new NotFoundException("order is not found"));

                order.setOrderState(OrderState.CONFIRMED);

                order.setCarrierId(response.getCarrierId());

                return order;
        }).toList();

        orderRepository.saveAll(assignedOrders);

        assignedOrders.forEach(order -> publishOrderConfirmedEvent(order));

    }

    private void publishOrderConfirmedEvent(Order order){

        var volume = order.getCargoDetails().getLength() * order.getCargoDetails().getHeight() * order.getCargoDetails().getWidth();

        var orderConfirmedEvent = OrderConfirmedEvent.builder()
                .orderId(order.getId())
                .carrierId(order.getCarrierId())
                .clientId(order.getClientId())
                .clientEmail(order.getClientEmail())
                .weight(order.getCargoDetails().getWeight())
                .distance(order.getDistance())
                .volume(volume)
                .origin(order.getOrigin())
                .destination(order.getDestination())
                .warehouseId(order.getWareHouseId())
                .priority(order.getPriorityLevel())
                .confirmationTime(LocalDateTime.now())
                .expectedTime(expectedTime(order.getPriorityLevel()))
                .build();
        kafkaProducer.sendOrderConfirmedEvent(orderConfirmedEvent);
        log.info("Order is published {}", order.getId());
    }

    public boolean deleteOrder(String userId, CancelOrderRequest orderRequest){
        var order = getOrderById(orderRequest.getOrderId());

        if(!order.getClientId().equals(userId)) {
            throw new PermissionDeniedException("You cannot delete another persons order");}

        var orderCancelledEvent = OrderCancelledEvent.builder()
                            .orderId(order.getId())
                                .clientId(order.getClientId())
                                 .clientEmail(order.getClientEmail())
                                    .warehouseId(order.getWareHouseId())
                                        .carrierId(order.getCarrierId())
                                        .reason(orderRequest.getReason())
                                            .build();

        kafkaProducer.sendCancelOrderEvent(orderCancelledEvent);

        orderRepository.delete(order);

        return true;
    }

    private ExpectedTimeResponse expectedTime(PriorityLevel priorityLevel){

        LocalDateTime expectedPickedUp = switch (priorityLevel){
            case URGENT -> LocalDateTime.now().plusHours(7);
            case IMPORTANT -> LocalDateTime.now().plusDays(3);
            case NON_IMPORTANT -> LocalDateTime.now().plusDays(4);
        };

        LocalDateTime expectedAtHub = switch (priorityLevel){
            case URGENT -> LocalDateTime.now().plusHours(12);
            case IMPORTANT -> LocalDateTime.now().plusDays(3);
            case NON_IMPORTANT -> LocalDateTime.now().plusDays(5);
        };

        LocalDateTime expectedDeliveryAt = switch (priorityLevel){
            case URGENT -> LocalDateTime.now().plusDays(1).plusHours(5);
            case IMPORTANT -> LocalDateTime.now().plusDays(6);
            case NON_IMPORTANT -> LocalDateTime.now().plusDays(10);
        };

        return ExpectedTimeResponse.builder()
                        .expectedPickupAt(expectedPickedUp)
                        .expectedAtHubAt(expectedAtHub)
                        .expectedDeliveryAt(expectedDeliveryAt)
                        .build();
    }

    private List<Order> getListOfOrdersById(List<String> idList){
        return orderRepository.findAllById(idList);
    }


    public List<Order> getDraftOrders(){
        return orderRepository.findDraftOrders();
    }

    public Order getOrderById(String id){
        return orderRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Order could bot be found."));
    }

    public List<Order> getAllOrdersByIds(List<String> ids){
        return orderRepository.findAllById(ids);
    }

}
