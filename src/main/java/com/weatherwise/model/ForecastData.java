package com.weatherwise.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class ForecastData extends AbstractWeatherResponse {

    private List<WeatherData> forecastList;

    @Override
    public String getSummary() {
        int days = getDailyForecasts().size();
        return String.format("%s, %s — %d-day forecast available",
            getCityName(), getCountry(), days);
    }

    @Override
    public boolean isValid() {
        return getCityName()  != null
            && forecastList   != null
            && !forecastList.isEmpty();
    }

    public Map<String, List<WeatherData>> getDailyForecasts() {
        Map<String, List<WeatherData>> daily = new LinkedHashMap<>();
        if (forecastList == null) return daily;
        for (WeatherData slot : forecastList) {
            String date = slot.getDateTimeText() != null
                ? slot.getDateTimeText().substring(0, 10) : "unknown";
            daily.computeIfAbsent(date, k -> new ArrayList<>()).add(slot);
        }
        return daily;
    }
}
