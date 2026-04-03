package org.example.orderservicelogistics.model;

import lombok.*;
import org.example.orderservicelogistics.enums.OrderState;
import org.example.orderservicelogistics.enums.PriorityLevel;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "order")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Order {

    private String id;

    private String clientId;

    private String clientEmail;

    private String wareHouseId;

    private String carrierId;

    private String origin;

    private String destination;

    private double distance;

    private LocalDateTime assignedAt;

    private CargoDetails cargoDetails;

    private PriorityLevel priorityLevel;

    private OrderState orderState;

}
