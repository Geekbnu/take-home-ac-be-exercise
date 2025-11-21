package com.weather.domain;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Domain model representing weather forecast data.
 * This is the internal representation used throughout the application.
 */
public record WeatherForecast(
    String zipCode,
    Location location,
    CurrentWeather current,
    DailyForecast daily,
    LocalDateTime retrievedAt,
    boolean fromCache
) {
    
    public record Location(
        double latitude,
        double longitude,
        String displayName
    ) {}
    
    public record CurrentWeather(
        double temperature,
        String unit
    ) {}
    
    public record DailyForecast(
        List<DayForecast> days
    ) {}
    
    public record DayForecast(
        String date,
        double maxTemperature,
        double minTemperature,
        String unit
    ) {}
}