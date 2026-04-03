package org.example.orderservicelogistics.dto.response;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private String orderId;

    private String clientEmail;

    private double height;

    private double length;

    private double width;

    private double weight;
}
