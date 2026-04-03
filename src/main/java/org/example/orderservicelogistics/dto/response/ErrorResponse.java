package org.example.orderservicelogistics.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private LocalDateTime timeStamp;
    private int status;
    private String errorCode;
    private String message;
    private String path;
}
