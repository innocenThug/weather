package com.weatherwise.controller;

import com.weatherwise.entity.SearchHistory;
import com.weatherwise.model.ForecastData;
import com.weatherwise.model.WeatherData;
import com.weatherwise.service.SearchHistoryService;
import com.weatherwise.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/weather")
@RequiredArgsConstructor
@Tag(name = "Weather API", description = "Endpoints for weather data and search history")
public class WeatherApiController {

    private final WeatherService       weatherService;
    private final SearchHistoryService searchHistoryService;

    @GetMapping("/current")
    @Operation(summary = "Get current weather",
               description = "Returns real-time weather for a given city")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Weather data returned"),
        @ApiResponse(responseCode = "404", description = "City not found"),
        @ApiResponse(responseCode = "401", description = "Invalid API key")
    })
    public ResponseEntity<WeatherData> getCurrentWeather(
            @Parameter(description = "City name e.g. London, Tokyo, Mumbai")
            @RequestParam String city) {
        return ResponseEntity.ok(weatherService.getCurrentWeather(city));
    }

    @GetMapping("/forecast")
    @Operation(summary = "Get 5-day forecast",
               description = "Returns 3-hourly slots for the next 5 days")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Forecast data returned"),
        @ApiResponse(responseCode = "404", description = "City not found")
    })
    public ResponseEntity<ForecastData> getForecast(
            @Parameter(description = "City name")
            @RequestParam String city) {
        return ResponseEntity.ok(weatherService.getForecast(city));
    }

    @GetMapping("/history")
    @Operation(summary = "Get search history",
               description = "Returns last 10 searches for the current session")
    public ResponseEntity<List<SearchHistory>> getHistory(HttpSession session) {
        return ResponseEntity.ok(
            searchHistoryService.getSessionHistory(session.getId()));
    }

    @GetMapping("/trending")
    @Operation(summary = "Trending cities",
               description = "Returns top 5 most searched cities globally")
    public ResponseEntity<Map<String, Long>> getTrending() {
        return ResponseEntity.ok(searchHistoryService.getTrendingCities());
    }

    @DeleteMapping("/history")
    @Operation(summary = "Clear search history",
               description = "Clears all search history for the current session")
    public ResponseEntity<String> clearHistory(HttpSession session) {
        searchHistoryService.clearSessionHistory(session.getId());
        return ResponseEntity.ok("History cleared");
    }

    @GetMapping("/health")
    @Operation(summary = "Health check")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("WeatherWise API is running");
    }
}
