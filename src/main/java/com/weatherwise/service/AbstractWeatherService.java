package com.weatherwise.service;

import com.weatherwise.config.AppConfig;
import com.weatherwise.exception.WeatherException;
import com.weatherwise.model.AbstractWeatherResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Template Method Pattern - defines the fixed skeleton of a weather API call.
 * Subclasses implement: buildUrl(), mapResponse(), getServiceName().
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractWeatherService<T extends AbstractWeatherResponse> {

    protected final RestTemplate restTemplate;
    protected final AppConfig    appConfig;

    /** Fixed algorithm - validate, build URL, call API, map, validate result. */
    public final T fetch(String city) {
        validateCity(city);
        String url = buildUrl(city);
        log.debug("[{}] Fetching: {}", getServiceName(), url);
        Map<?, ?> raw = callApi(url, city);
        T result = mapResponse(raw, city);
        if (!result.isValid()) {
            throw new WeatherException("Incomplete data received for: " + city, city);
        }
        log.info("[{}] Success for: {}", getServiceName(), city);
        return result;
    }

    protected abstract String buildUrl(String city);
    protected abstract T      mapResponse(Map<?, ?> raw, String city);
    protected abstract String getServiceName();

    protected void validateCity(String city) {
        if (city == null || city.isBlank())
            throw new WeatherException("City name cannot be empty", "");
        if (city.length() > 100)
            throw new WeatherException("City name is too long", city);
    }

    protected Map<?, ?> callApi(String url, String city) {
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new WeatherException("City not found: " + city, city, HttpStatus.NOT_FOUND);
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new WeatherException("Invalid API key", city, HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            log.error("[{}] API call failed for {}: {}", getServiceName(), city, e.getMessage());
            throw new WeatherException("Failed to fetch weather data", city,
                HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    protected String baseUrl(String endpoint, String city) {
        return String.format("%s/%s?q=%s&appid=%s&units=%s&lang=en",
            appConfig.getBaseUrl(), endpoint, city,
            appConfig.getApiKey(), appConfig.getUnits());
    }
}
