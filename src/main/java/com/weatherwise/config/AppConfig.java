package com.weatherwise.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.base-url}")
    private String baseUrl;

    @Value("${weather.api.units}")
    private String units;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * Render injects DATABASE_URL as postgresql://...
     * Spring requires jdbc:postgresql://...
     * This bean fixes the prefix before the datasource is created.
     */
    @Bean
    public static BeanFactoryPostProcessor dataSourceUrlFixer() {
        return beanFactory -> {
            String dbUrl = System.getenv("DATABASE_URL");
            if (dbUrl != null && dbUrl.startsWith("postgresql://")) {
                System.setProperty("DATABASE_URL",
                    dbUrl.replace("postgresql://", "jdbc:postgresql://"));
            }
        };
    }

    public String getApiKey()  { return apiKey;  }
    public String getBaseUrl() { return baseUrl; }
    public String getUnits()   { return units;   }
}
