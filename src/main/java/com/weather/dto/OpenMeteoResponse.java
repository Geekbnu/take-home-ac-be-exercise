package com.weather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO for Open-Meteo Weather API response.
 * Maps the JSON response from Open-Meteo to Java objects.
 */
public record OpenMeteoResponse(
    @JsonProperty("latitude") double latitude,
    @JsonProperty("longitude") double longitude,
    @JsonProperty("current") CurrentWeather current,
    @JsonProperty("daily") DailyWeather daily,
    @JsonProperty("current_units") CurrentUnits currentUnits,
    @JsonProperty("daily_units") DailyUnits dailyUnits
) {
    
    public record CurrentWeather(
        @JsonProperty("time") String time,
        @JsonProperty("temperature_2m") double temperature
    ) {}
    
    public record DailyWeather(
        @JsonProperty("time") List<String> time,
        @JsonProperty("temperature_2m_max") List<Double> temperatureMax,
        @JsonProperty("temperature_2m_min") List<Double> temperatureMin
    ) {}
    
    public record CurrentUnits(
        @JsonProperty("temperature_2m") String temperature
    ) {}
    
    public record DailyUnits(
        @JsonProperty("temperature_2m_max") String temperatureMax,
        @JsonProperty("temperature_2m_min") String temperatureMin
    ) {}
}