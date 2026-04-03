package org.example.orderservicelogistics.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.orderservicelogistics.dto.request.CancelOrderRequest;
import org.example.orderservicelogistics.dto.request.CreateOrderRequest;
import org.example.orderservicelogistics.dto.response.GeneralResponseDto;
import org.example.orderservicelogistics.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping()
    public ResponseEntity<GeneralResponseDto<String>> createOrder(@RequestHeader("X-User-Id") String userId,
                                                                  @RequestHeader("X-User-Email") String userEmail,
                                                                  @Valid @RequestBody CreateOrderRequest orderRequest){
        var response = GeneralResponseDto.<String>builder()
                .data(orderService.createOrder(userId, userEmail,orderRequest))
                .message("Order created successfully")
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/cancel")
    public ResponseEntity<GeneralResponseDto<Boolean>> cancelOrder(@RequestHeader("X-User-Id") String userId,
                                                                   @Valid @RequestBody CancelOrderRequest orderRequest){
        var response= GeneralResponseDto.<Boolean>builder()
                .message("Successful")
                .data(orderService.deleteOrder(userId, orderRequest))
                .build();
        return ResponseEntity.ok(response);
    }
}
