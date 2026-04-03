package org.example.orderservicelogistics.dto.response;

import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class GeneralResponseDto <T>{
    private String message;
    private T data;
}
