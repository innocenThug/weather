package com.weatherwise.service;

import com.weatherwise.model.ForecastData;
import com.weatherwise.model.WeatherData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Facade - controllers talk only to this class.
 * Delegates internally to specialized abstract subclasses.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    private final CurrentWeatherService  currentWeatherService;
    private final ForecastWeatherService forecastWeatherService;

    public WeatherData getCurrentWeather(String city) {
        return currentWeatherService.fetch(city);
    }

    public ForecastData getForecast(String city) {
        return forecastWeatherService.fetch(city);
    }
}
