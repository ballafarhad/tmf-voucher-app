package com.platform.tmf620.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<TmfError> handleNotFound(ResourceNotFoundException ex) {
        TmfError error = TmfError.builder()
                .code("404")
                .reason("Resource Not Found")
                .message(ex.getMessage())
                .status("404")
                .type("Error")
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<TmfError> handleGeneral(Exception ex) {
        TmfError error = TmfError.builder()
                .code("500")
                .reason("Internal Server Error")
                .message("An unexpected error occurred")
                .status("500")
                .type("Error")
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}