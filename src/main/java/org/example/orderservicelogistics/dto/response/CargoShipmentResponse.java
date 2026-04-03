package org.example.orderservicelogistics.dto.response;


import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CargoShipmentResponse {
    private String orderId;
    private String carrierId;
//    private double height;
//    private double length;
//    private double width;
//    private double weight;

//    private String wareHouseId;
}