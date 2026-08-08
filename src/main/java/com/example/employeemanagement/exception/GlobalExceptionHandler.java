package com.example.employeemanagement.exception;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(EmployeeException.class)
    public ResponseEntity<Map<String, String>> handleEmployeeException(EmployeeException ex) {
        String message = ex.getMessage() == null ? "Employee request failed." : ex.getMessage();
        log.warn("Employee request rejected: {}", message);
        return ResponseEntity.badRequest().body(Map.of(
                "status", "Failed",
                "message", message));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .filter(errorMessage -> errorMessage != null && !errorMessage.isBlank())
                .findFirst()
                .orElse("Validation failed.");
        log.warn("Employee request validation failed: {}", message);
        return ResponseEntity.badRequest().body(Map.of(
                "status", "Failed",
                "message", message));
    }
}
