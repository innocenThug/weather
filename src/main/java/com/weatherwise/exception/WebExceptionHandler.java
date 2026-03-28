package com.weatherwise.exception;

import com.weatherwise.controller.WeatherController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@Slf4j
@ControllerAdvice(assignableTypes = WeatherController.class)
public class WebExceptionHandler {

    @ExceptionHandler(WeatherException.class)
    public ModelAndView handleWeatherException(WeatherException ex) {
        log.error("Web error for city '{}': {}", ex.getCity(), ex.getMessage());
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("message", ex.getMessage());
        mav.addObject("city",    ex.getCity());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGeneral(Exception ex) {
        log.error("Unexpected web error: {}", ex.getMessage(), ex);
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("message", "An unexpected error occurred. Please try again.");
        mav.addObject("city",    "");
        return mav;
    }
}
