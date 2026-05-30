package com.weatherwise.service;

import com.weatherwise.config.AppConfig;
import com.weatherwise.exception.WeatherException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

// ① @ExtendWith(MockitoExtension.class) tells JUnit to activate Mockito.
//    Mockito will create the @Mock fields for us automatically —
//    no need for Mockito.mock(RestTemplate.class) boilerplate.
@ExtendWith(MockitoExtension.class)
class AbstractWeatherServiceTest {

    // ② @Mock creates a fake RestTemplate.
    //    The real one would make an actual HTTP call — we don't want that in tests.
    @Mock
    private RestTemplate restTemplate;

    // ③ @Mock creates a fake AppConfig so we can control what getBaseUrl() returns.
    @Mock
    private AppConfig appConfig;

    // ④ CurrentWeatherService is the concrete subclass we use to exercise
    //    the abstract parent's logic (validateCity, callApi, fetch).
    private CurrentWeatherService service;

    @BeforeEach
    void setUp() {
        // ⑤ Stub AppConfig to return predictable values.
        //    when(...).thenReturn(...) is Mockito's syntax for "when this method
        //    is called, return this value instead of doing real work."
        when(appConfig.getBaseUrl()).thenReturn("http://api.test");
        when(appConfig.getApiKey()).thenReturn("test-key");
        when(appConfig.getUnits()).thenReturn("metric");

        service = new CurrentWeatherService(restTemplate, appConfig);
    }

    // ⑥ validateCity() must throw WeatherException for a null city.
    //    assertThrows returns the exception so we can also inspect its message.
    @Test
    void fetch_throwsWeatherExceptionForNullCity() {
        WeatherException ex = assertThrows(
            WeatherException.class,
            () -> service.fetch(null)
        );
        assertTrue(ex.getMessage().contains("empty"));
    }

    // ⑦ Same for a blank string — trimmed whitespace is still an empty city.
    @Test
    void fetch_throwsWeatherExceptionForBlankCity() {
        assertThrows(WeatherException.class, () -> service.fetch("   "));
    }

    // ⑧ A city name of 101 characters must be rejected.
    //    We generate the string programmatically so the limit is obvious in code.
    @Test
    void fetch_throwsWeatherExceptionForTooLongCity() {
        String longCity = "A".repeat(101); // 101 chars — over the 100-char limit
        assertThrows(WeatherException.class, () -> service.fetch(longCity));
    }

    // ⑨ A 404 from the OpenWeatherMap API means "city not found".
    //    We stub RestTemplate to throw the matching Spring exception,
    //    then verify our service re-wraps it as a WeatherException with NOT_FOUND status.
    @Test
    void fetch_throwsWeatherExceptionWithNotFoundStatusWhenCityMissing() {
        when(restTemplate.getForObject(anyString(), eq(Map.class)))
            .thenThrow(HttpClientErrorException.NotFound.class);

        WeatherException ex = assertThrows(
            WeatherException.class,
            () -> service.fetch("Atlantis")
        );

        // ⑩ We verify BOTH the status AND that our message mentions the city name —
        //    two behaviors in one test because they're part of the same contract.
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertTrue(ex.getMessage().contains("Atlantis"));
    }

    // ⑪ Any unexpected exception (timeout, 500, etc.) must surface as
    //    INTERNAL_SERVER_ERROR rather than leaking a raw stack trace to the client.
    @Test
    void fetch_throwsWeatherExceptionWithInternalServerErrorOnUnexpectedException() {
        when(restTemplate.getForObject(anyString(), eq(Map.class)))
            .thenThrow(new RuntimeException("connection reset"));

        WeatherException ex = assertThrows(
            WeatherException.class,
            () -> service.fetch("London")
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.getStatus());
    }
}