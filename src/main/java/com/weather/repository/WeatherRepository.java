package com.weather.repository;

import com.weather.domain.WeatherForecast;

/**
 * Repository interface for weather data operations.
 * Follows the Repository pattern to abstract external API calls.
 */
public interface WeatherRepository {
    
    /**
     * Fetches weather forecast for given coordinates.
     * 
     * @param latitude The latitude coordinate
     * @param longitude The longitude coordinate
     * @return Weather forecast data including current and daily forecasts
     * @throws com.weather.exception.ExternalServiceException if service call fails
     */
    WeatherData getWeatherForecast(double latitude, double longitude);
    
    /**
     * Record to hold weather data from external API.
     */
    record WeatherData(
        WeatherForecast.CurrentWeather current,
        WeatherForecast.DailyForecast daily
    ) {}
}