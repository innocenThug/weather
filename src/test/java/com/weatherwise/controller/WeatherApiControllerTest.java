package com.weatherwise.controller;

import com.weatherwise.exception.WeatherException;
import com.weatherwise.model.WeatherData;
import com.weatherwise.service.SearchHistoryService;
import com.weatherwise.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// ① @WebMvcTest loads ONLY the web layer: controllers, filters, exception handlers.
//    It does NOT start a full Spring context or connect to a database.
//    This makes it 10× faster than @SpringBootTest.
//    We scope it to WeatherApiController so only that controller is loaded.
@WebMvcTest(WeatherApiController.class)
class WeatherApiControllerTest {

    // ② MockMvc lets us fire fake HTTP requests and assert on the response
    //    without actually starting a server.
    @Autowired
    private MockMvc mockMvc;

    // ③ @MockBean is the Spring version of Mockito's @Mock.
    //    It creates a mock AND registers it in the Spring context so the
    //    controller can @Autowired it normally.
    @MockBean
    private WeatherService weatherService;

    @MockBean
    private SearchHistoryService searchHistoryService;

    // ④ Happy path: service returns data → controller must respond 200 OK
    //    with the city name somewhere in the JSON body.
    @Test
    void getCurrentWeather_returns200AndWeatherData() throws Exception {
        // Arrange: build a minimal valid WeatherData the service will return.
        WeatherData data = new WeatherData();
        data.setCityName("Delhi");
        data.setCountry("IN");
        data.setTemperature(38.0);
        data.setDescription("haze");

        // when(...).thenReturn(...) — Mockito stub. When the controller calls
        // weatherService.getCurrentWeather("Delhi"), return our fake object.
        when(weatherService.getCurrentWeather("Delhi")).thenReturn(data);

        // Act + Assert: perform GET and chain matchers.
        mockMvc.perform(get("/api/v1/weather/current")
                    .param("city", "Delhi")               // ?city=Delhi
                    .accept(MediaType.APPLICATION_JSON))  // Accept: application/json
               .andExpect(status().isOk())                // HTTP 200
               // ⑤ jsonPath() uses JSONPath syntax to drill into the response body.
               //    "$.cityName" reads the top-level "cityName" field.
               .andExpect(jsonPath("$.cityName").value("Delhi"))
               .andExpect(jsonPath("$.temperature").value(38.0));
    }

    // ⑥ When the service throws WeatherException(NOT_FOUND),
    //    our ApiExceptionHandler should translate it to HTTP 404.
    //    This test verifies the controller + exception handler wire-up together.
    @Test
    void getCurrentWeather_returns404WhenCityNotFound() throws Exception {
        when(weatherService.getCurrentWeather("Narnia"))
            .thenThrow(new WeatherException("City not found: Narnia", "Narnia",
                                            HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/v1/weather/current")
                    .param("city", "Narnia")
                    .accept(MediaType.APPLICATION_JSON))
               .andExpect(status().isNotFound()); // HTTP 404
    }

    // ⑦ /health is a no-auth, no-db endpoint — it must always return 200.
    //    Simple but proves the route is mapped and the server can start.
    @Test
    void healthCheck_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/weather/health"))
               .andExpect(status().isOk())
               .andExpect(content().string("WeatherWise API is running"));
    }

    // ⑧ /trending delegates to searchHistoryService.getTrendingCities().
    //    We stub it to return a known map and verify the JSON shape.
    @Test
    void getTrending_returnsMapOfCitiesAndCounts() throws Exception {
        when(searchHistoryService.getTrendingCities())
            .thenReturn(Map.of("Mumbai", 42L, "Delhi", 35L));

        mockMvc.perform(get("/api/v1/weather/trending")
                    .accept(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               // Verify at least one key exists in the returned JSON object
               .andExpect(jsonPath("$.Mumbai").value(42));
    }

    // ⑨ DELETE /history clears history and returns the confirmation string.
    //    No body to inspect — status + content string is enough.
    @Test
    void clearHistory_returns200WithConfirmationMessage() throws Exception {
        mockMvc.perform(delete("/api/v1/weather/history"))
               .andExpect(status().isOk())
               .andExpect(content().string("History cleared"));
    }
}