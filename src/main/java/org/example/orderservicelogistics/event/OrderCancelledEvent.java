package org.example.orderservicelogistics.event;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancelledEvent {
    private String orderId;
    private String clientId;
    private String clientEmail;
    private String warehouseId;
    private String carrierId;
    private String reason;
}
