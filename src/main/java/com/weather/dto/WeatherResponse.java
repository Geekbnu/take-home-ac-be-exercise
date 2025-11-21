package com.weather.dto;

import com.weather.domain.WeatherForecast;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for weather forecast API endpoint.
 * This is what gets returned to the client.
 */
@Schema(description = "Weather forecast response")
public record WeatherResponse(
    @Schema(description = "Zip code used for the query", example = "10001")
    String zipCode,
    
    @Schema(description = "Location information")
    LocationInfo location,
    
    @Schema(description = "Current weather conditions")
    CurrentWeatherInfo current,
    
    @Schema(description = "Daily forecast for upcoming days")
    DailyForecastInfo daily,
    
    @Schema(description = "Timestamp when data was retrieved")
    LocalDateTime retrievedAt,
    
    @Schema(description = "Indicates if the result was retrieved from cache")
    boolean cached
) {
    
    @Schema(description = "Location coordinates and name")
    public record LocationInfo(
        @Schema(description = "Latitude", example = "40.7128")
        double latitude,
        
        @Schema(description = "Longitude", example = "-74.0060")
        double longitude,
        
        @Schema(description = "Human-readable location name", example = "New York, NY, USA")
        String displayName
    ) {}
    
    @Schema(description = "Current weather information")
    public record CurrentWeatherInfo(
        @Schema(description = "Current temperature", example = "22.5")
        double temperature,
        
        @Schema(description = "Temperature unit", example = "°C")
        String unit
    ) {}
    
    @Schema(description = "Daily forecast information")
    public record DailyForecastInfo(
        @Schema(description = "List of daily forecasts")
        List<DayForecastInfo> days
    ) {}
    
    @Schema(description = "Single day forecast")
    public record DayForecastInfo(
        @Schema(description = "Date in ISO format", example = "2024-01-15")
        String date,
        
        @Schema(description = "Maximum temperature", example = "25.0")
        double maxTemperature,
        
        @Schema(description = "Minimum temperature", example = "18.0")
        double minTemperature,
        
        @Schema(description = "Temperature unit", example = "°C")
        String unit
    ) {}
    
    /**
     * Factory method to create WeatherResponse from domain model.
     */
    public static WeatherResponse fromDomain(WeatherForecast forecast) {
        return new WeatherResponse(
            forecast.zipCode(),
            new LocationInfo(
                forecast.location().latitude(),
                forecast.location().longitude(),
                forecast.location().displayName()
            ),
            new CurrentWeatherInfo(
                forecast.current().temperature(),
                forecast.current().unit()
            ),
            new DailyForecastInfo(
                forecast.daily().days().stream()
                    .map(day -> new DayForecastInfo(
                        day.date(),
                        day.maxTemperature(),
                        day.minTemperature(),
                        day.unit()
                    ))
                    .toList()
            ),
            forecast.retrievedAt(),
            forecast.fromCache()
        );
    }
}