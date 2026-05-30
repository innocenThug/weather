package com.weatherwise.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeatherDataTest {

    // ① A fresh WeatherData object before every test.
    //    @BeforeEach means JUnit calls this method before EACH @Test, so tests can't accidentally share mutated state.
    private WeatherData weather;

    @BeforeEach
    void setUp() {
        weather = new WeatherData();
        weather.setCityName("Mumbai");
        weather.setCountry("IN");
        weather.setTemperature(32.5);
        weather.setDescription("clear sky");
        weather.setIconCode("01d");
        weather.setWindDegree(90);  // Due East
    }

    // ② isValid() should return true when the two required fields are present.
    //    We're testing our own business rule, not Lombok or Java itself.
    @Test
    void isValid_returnsTrueWhenRequiredFieldsPresent() {
        assertTrue(weather.isValid(),
            "WeatherData with cityName + description must be valid");
    }

    // ③ isValid() must reject an object with a blank cityName.
    //    "blank" includes whitespace-only strings — isBlank() handles that,
    //    so we test both null and blank explicitly.
    @Test
    void isValid_returnsFalseWhenCityNameIsNull() {
        weather.setCityName(null);
        assertFalse(weather.isValid());
    }

    @Test
    void isValid_returnsFalseWhenCityNameIsBlank() {
        weather.setCityName("   ");
        assertFalse(weather.isValid());
    }

    // ④ isValid() must also reject missing description.
    @Test
    void isValid_returnsFalseWhenDescriptionIsNull() {
        weather.setDescription(null);
        assertFalse(weather.isValid());
    }

    // ⑤ getWindDirection() converts 0-360° into a compass label.
    //    We pin three cases so a future refactor can't silently break the math.
    @Test
    void getWindDirection_returnsCorrectCompassLabel() {
        // 90° is due East
        assertEquals("E", weather.getWindDirection());

        weather.setWindDegree(0);
        assertEquals("N", weather.getWindDirection());

        weather.setWindDegree(225);
        assertEquals("SW", weather.getWindDirection());
    }

    // ⑥ getWeatherClass() drives CSS class names on the frontend.
    //    If this breaks, the UI shows the wrong background — worth protecting.
    @Test
    void getWeatherClass_returnsSunnyForClearSkyDescription() {
        assertEquals("sunny", weather.getWeatherClass());
    }

    @Test
    void getWeatherClass_returnsRainyForRainDescription() {
        weather.setDescription("light rain");
        assertEquals("rainy", weather.getWeatherClass());
    }

    @Test
    void getWeatherClass_returnsDefaultForUnknownDescription() {
        weather.setDescription("volcanic ash");
        assertEquals("default", weather.getWeatherClass());
    }

    // ⑦ getSummary() is what the API and UI display — format must be stable.
    @Test
    void getSummary_formatsCorrectly() {
        String summary = weather.getSummary();
        // assertAll runs every assertion even if one fails,
        // giving you the full picture in one test run.
        assertAll(
            () -> assertTrue(summary.contains("Mumbai")),
            () -> assertTrue(summary.contains("IN")),
            () -> assertTrue(summary.contains("32.5")),
            () -> assertTrue(summary.contains("clear sky"))
        );
    }
}