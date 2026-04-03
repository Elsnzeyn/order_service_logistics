package org.example.orderservicelogistics.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.orderservicelogistics.model.CargoDetails;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotBlank
    private String origin;

    @NotBlank
    private String destination;

    @NotNull
    private CargoDetails cargoDetails;

    @NotBlank
    private String priorityLevel;

}
