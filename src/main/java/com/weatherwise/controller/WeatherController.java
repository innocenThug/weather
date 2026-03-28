package com.weatherwise.controller;

import com.weatherwise.entity.SearchHistory;
import com.weatherwise.model.ForecastData;
import com.weatherwise.model.WeatherData;
import com.weatherwise.service.SearchHistoryService;
import com.weatherwise.service.WeatherService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService       weatherService;
    private final SearchHistoryService searchHistoryService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        Map<String, Long>   trending       = searchHistoryService.getTrendingCities();
        List<SearchHistory> sessionHistory = searchHistoryService.getSessionHistory(session.getId());

        model.addAttribute("trending",       trending);
        model.addAttribute("sessionHistory", sessionHistory);
        return "index";
    }

    @GetMapping("/weather")
    public String getWeather(
            @RequestParam(defaultValue = "London") String city,
            Model model,
            HttpSession session) {

        log.info("Weather request for: {}", city);

        WeatherData  current  = weatherService.getCurrentWeather(city);
        ForecastData forecast = weatherService.getForecast(city);

        searchHistoryService.saveSearch(current, session.getId());

        List<SearchHistory> sessionHistory =
            searchHistoryService.getSessionHistory(session.getId());

        // City background image from Unsplash (no API key needed)
        String bgImageUrl = "https://source.unsplash.com/1600x900/?"
            + current.getCityName().toLowerCase().replace(" ", "+")
            + "+city+skyline";

        model.addAttribute("weather",        current);
        model.addAttribute("forecast",       forecast);
        model.addAttribute("city",           city);
        model.addAttribute("bgImageUrl",     bgImageUrl);
        model.addAttribute("sessionHistory", sessionHistory);
        model.addAttribute("trending",       searchHistoryService.getTrendingCities());

        return "weather";
    }

    @PostMapping("/history/clear")
    public String clearHistory(HttpSession session) {
        searchHistoryService.clearSessionHistory(session.getId());
        return "redirect:/";
    }
}
