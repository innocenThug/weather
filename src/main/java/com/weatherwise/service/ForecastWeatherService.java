package com.weatherwise.service;

import com.weatherwise.config.AppConfig;
import com.weatherwise.model.ForecastData;
import com.weatherwise.model.WeatherData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ForecastWeatherService extends AbstractWeatherService<ForecastData> {

    private final CurrentWeatherService currentWeatherService;

    public ForecastWeatherService(RestTemplate restTemplate,
                                  AppConfig appConfig,
                                  CurrentWeatherService currentWeatherService) {
        super(restTemplate, appConfig);
        this.currentWeatherService = currentWeatherService;
    }

    @Override
    protected String getServiceName() { return "ForecastWeatherService"; }

    @Override
    protected String buildUrl(String city) { return baseUrl("forecast", city); }

    @Override
    @Cacheable(value = "forecast", key = "#city.toLowerCase()")
    public ForecastData fetch(String city) { return super.fetch(city); }

    @Override
    @SuppressWarnings("unchecked")
    protected ForecastData mapResponse(Map<?, ?> raw, String city) {
        ForecastData forecast = new ForecastData();

        Map<?, ?> cityMap = (Map<?, ?>) raw.get("city");
        forecast.setCityName((String) cityMap.get("name"));
        forecast.setCountry((String) cityMap.get("country"));

        List<?> list = (List<?>) raw.get("list");
        List<WeatherData> slots = new ArrayList<>();
        if (list != null) {
            for (Object item : list) {
                Map<?, ?> slotMap = (Map<?, ?>) item;
                WeatherData slot = currentWeatherService.mapResponse(slotMap, city);
                slot.setDateTimeText((String) slotMap.get("dt_txt"));
                slots.add(slot);
            }
        }
        forecast.setForecastList(slots);
        return forecast;
    }
}
