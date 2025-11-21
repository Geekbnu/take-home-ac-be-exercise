package com.weather.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Configuration properties for external weather APIs.
 */
@ConfigurationProperties(prefix = "weather.api")
@Validated
public record WeatherApiProperties(
    NominatimConfig nominatim,
    OpenMeteoConfig openMeteo
) {
    
    public record NominatimConfig(
        @NotBlank String baseUrl,
        @Positive int connectTimeout,
        @Positive int readTimeout
    ) {}
    
    public record OpenMeteoConfig(
        @NotBlank String baseUrl,
        @Positive int connectTimeout,
        @Positive int readTimeout
    ) {}
}