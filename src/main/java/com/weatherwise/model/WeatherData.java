package com.weatherwise.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WeatherData extends AbstractWeatherResponse {

    private double temperature;
    private double feelsLike;
    private double tempMin;
    private double tempMax;
    private int    humidity;
    private int    pressure;
    private double windSpeed;
    private int    windDegree;
    private String description;
    private String iconCode;
    private long   sunrise;
    private long   sunset;
    private int    visibility;
    private int    cloudiness;
    private String dateTimeText;

    @Override
    public String getSummary() {
        return String.format("%s, %s — %.1f°C, %s",
            getCityName(), getCountry(), temperature, description);
    }

    @Override
    public boolean isValid() {
        return getCityName() != null && !getCityName().isBlank()
            && description   != null;
    }

    public String getIconUrl() {
        return "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";
    }

    public String getWindDirection() {
        String[] dirs = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        return dirs[(int) Math.round(windDegree / 45.0) % 8];
    }

    public String getWeatherClass() {
        if (description == null) return "cloudy";
        String d = description.toLowerCase();
        if (d.contains("clear"))                          return "sunny";
        if (d.contains("cloud"))                          return "cloudy";
        if (d.contains("rain") || d.contains("drizzle")) return "rainy";
        if (d.contains("snow"))                           return "snowy";
        if (d.contains("thunder"))                        return "stormy";
        return "default";
    }
}
