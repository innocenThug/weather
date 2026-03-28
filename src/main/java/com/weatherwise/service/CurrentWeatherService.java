package com.weatherwise.service;

import com.weatherwise.config.AppConfig;
import com.weatherwise.model.WeatherData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CurrentWeatherService extends AbstractWeatherService<WeatherData> {

    public CurrentWeatherService(RestTemplate restTemplate, AppConfig appConfig) {
        super(restTemplate, appConfig);
    }

    @Override
    protected String getServiceName() { return "CurrentWeatherService"; }

    @Override
    protected String buildUrl(String city) { return baseUrl("weather", city); }

    @Override
    @Cacheable(value = "currentWeather", key = "#city.toLowerCase()")
    public WeatherData fetch(String city) { return super.fetch(city); }

    @Override
    @SuppressWarnings("unchecked")
    public WeatherData mapResponse(Map<?, ?> raw, String city) {
        WeatherData data = new WeatherData();

        data.setCityName((String) raw.get("name"));
        data.setTimestamp(((Number) raw.get("dt")).longValue());

        Map<?, ?> main = (Map<?, ?>) raw.get("main");
        data.setTemperature(((Number) main.get("temp")).doubleValue());
        data.setFeelsLike(((Number) main.get("feels_like")).doubleValue());
        data.setTempMin(((Number) main.get("temp_min")).doubleValue());
        data.setTempMax(((Number) main.get("temp_max")).doubleValue());
        data.setHumidity(((Number) main.get("humidity")).intValue());
        data.setPressure(((Number) main.get("pressure")).intValue());

        Map<?, ?> wind = (Map<?, ?>) raw.get("wind");
        data.setWindSpeed(((Number) wind.get("speed")).doubleValue());
        data.setWindDegree(wind.get("deg") != null
            ? ((Number) wind.get("deg")).intValue() : 0);

        List<?> weatherList = (List<?>) raw.get("weather");
        if (weatherList != null && !weatherList.isEmpty()) {
            Map<?, ?> w = (Map<?, ?>) weatherList.get(0);
            data.setDescription((String) w.get("description"));
            data.setIconCode((String) w.get("icon"));
        }

        Map<?, ?> sys = (Map<?, ?>) raw.get("sys");
        if (sys != null) {
            data.setCountry((String) sys.get("country"));
            if (sys.get("sunrise") != null)
                data.setSunrise(((Number) sys.get("sunrise")).longValue());
            if (sys.get("sunset") != null)
                data.setSunset(((Number) sys.get("sunset")).longValue());
        }

        if (raw.get("visibility") != null)
            data.setVisibility(((Number) raw.get("visibility")).intValue());

        Map<?, ?> clouds = (Map<?, ?>) raw.get("clouds");
        if (clouds != null)
            data.setCloudiness(((Number) clouds.get("all")).intValue());

        return data;
    }
}
