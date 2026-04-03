package org.example.orderservicelogistics.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CargoDetailsRequest {

    @NotNull
    @Positive(message = "weight annot be negative")
    private double weight;

    @NotNull
    @Positive(message = " length cannot be negative")
    private double length;

    @NotNull
    @Positive(message = "width annot be negative")
    private double width;

    @NotNull
    @Positive(message = "height annot be negative")
    private double height;

    @NotBlank
    @Size(min = 4, max =150)
    private String description;
}
