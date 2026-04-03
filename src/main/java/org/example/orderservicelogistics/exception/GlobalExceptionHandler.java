package org.example.orderservicelogistics.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservicelogistics.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;


@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> generalExceptionHandler(Exception e,
                                                                 HttpServletRequest request){

        log.warn("Unexpected error happened in {}", e.getMessage());

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server error", "SERVER_ERROR", request.getServletPath());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException e,
                                                                   HttpServletRequest request){
        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> String.format("%s : %S", error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining(", "));

        return buildResponse(HttpStatus.BAD_REQUEST.value(), message, "VALIDATION_EXCEPTION", request.getServletPath());
    }

    @ExceptionHandler(PermissionDeniedException.class)
    public ResponseEntity<ErrorResponse> handlePermissionDeniedException(PermissionDeniedException e,
                                                                 HttpServletRequest request){

        return buildResponse(HttpStatus.UNAUTHORIZED.value(), e.getMessage(), "PERMISSION_DENIED", request.getServletPath());
    }

    public ResponseEntity<ErrorResponse> buildResponse(int status, String message, String errorCode, String urlPath){
        return ResponseEntity.status(status).body(ErrorResponse.builder()
                                                            .path(urlPath)
                                                            .message(message)
                                                            .errorCode(errorCode)
                                                            .timeStamp(LocalDateTime.now())
                                                            .status(status)
                                                            .build());
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(NotFoundException e,
                                                                         HttpServletRequest request){

        return buildResponse(HttpStatus.BAD_REQUEST.value(),
                e.getMessage(), "NOT_FOUND_EXCEPTION", request.getServletPath());
    }

}
