package org.example.orderservicelogistics.event;


import lombok.*;
import org.example.orderservicelogistics.dto.response.ExpectedTimeResponse;
import org.example.orderservicelogistics.enums.PriorityLevel;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfirmedEvent {
    private String orderId;
    private String clientId;
    private String carrierId;
    private String clientEmail;
    private String warehouseId;
    private String origin;
    private String destination;
    private double distance;
    private double weight;
    private double volume;
    private PriorityLevel priority;
    private LocalDateTime confirmationTime;
    private ExpectedTimeResponse expectedTime;
}
