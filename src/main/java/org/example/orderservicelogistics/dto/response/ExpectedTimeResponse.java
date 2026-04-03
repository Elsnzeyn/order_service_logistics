package org.example.orderservicelogistics.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExpectedTimeResponse {
    private LocalDateTime expectedPickupAt;
    private LocalDateTime expectedAtHubAt;
    private LocalDateTime expectedDeliveryAt;
}
