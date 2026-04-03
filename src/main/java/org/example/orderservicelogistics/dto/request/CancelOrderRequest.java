package org.example.orderservicelogistics.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CancelOrderRequest {

    @NotBlank
    private String orderId;

    @NotBlank
    @Size(min = 5, max = 150, message = "Message length should be between 5 and 50 symbols")
    private String reason;
}
