package com.weatherwise.exception;

import com.weatherwise.controller.WeatherApiController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestControllerAdvice(assignableTypes = WeatherApiController.class)
public class ApiExceptionHandler {

    @ExceptionHandler(WeatherException.class)
    public ResponseEntity<Map<String, Object>> handleWeatherException(WeatherException ex) {
        log.error("API error for city '{}': {}", ex.getCity(), ex.getMessage());
        return ResponseEntity
            .status(ex.getStatus())
            .body(Map.of(
                "error",     ex.getMessage(),
                "city",      ex.getCity(),
                "status",    ex.getStatus().value(),
                "timestamp", LocalDateTime.now().toString()
            ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        log.error("Unexpected API error: {}", ex.getMessage(), ex);
        return ResponseEntity
            .internalServerError()
            .body(Map.of(
                "error",     "An unexpected error occurred",
                "timestamp", LocalDateTime.now().toString()
            ));
    }
}
