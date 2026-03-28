package com.weatherwise.exception;

import org.springframework.http.HttpStatus;

public class WeatherException extends RuntimeException {

    private final String     city;
    private final HttpStatus status;

    public WeatherException(String message, String city, HttpStatus status) {
        super(message);
        this.city   = city;
        this.status = status;
    }

    public WeatherException(String message, String city) {
        this(message, city, HttpStatus.NOT_FOUND);
    }

    public String     getCity()   { return city;   }
    public HttpStatus getStatus() { return status; }
}
