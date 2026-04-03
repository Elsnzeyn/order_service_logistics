package org.example.orderservicelogistics.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CargoDetails {

    private double weight;

    private double length;

    private double width;

    private double height;

    private String description;
}