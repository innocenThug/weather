package com.weatherwise.model;

import lombok.Data;

/**
 * Abstract base for all weather response models.
 * Holds fields common to both current weather and forecast.
 */
@Data
public abstract class AbstractWeatherResponse {

    private String cityName;
    private String country;
    private long   timestamp;

    /** Human-readable summary - each subclass defines its own format. */
    public abstract String getSummary();

    /** Whether the response contains enough data to be usable. */
    public abstract boolean isValid();
}
