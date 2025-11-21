package com.weather.controller;

import com.weather.domain.WeatherForecast;
import com.weather.dto.WeatherResponse;
import com.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for weather forecast operations.
 * Provides endpoints to retrieve weather information by zip code.
 */
@RestController
@RequestMapping("/api/v1/weather")
@Validated
@Tag(name = "Weather", description = "Weather forecast API")
public class WeatherController {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherController.class);
    
    private final WeatherService weatherService;
    
    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }
    
    /**
     * Get weather forecast for a given zip code.
     * 
     * @param zipCode US zip code (5 digits)
     * @return Weather forecast response
     */
    @Operation(
        summary = "Get weather forecast by zip code",
        description = "Retrieves current weather and 7-day forecast for a US zip code. " +
                     "Results are cached for 15 minutes."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved weather forecast",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = WeatherResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid zip code format",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Location not found for the given zip code",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error or external service failure",
            content = @Content(mediaType = "application/json")
        )
    })
    @GetMapping
    public ResponseEntity<WeatherResponse> getWeather(
        @Parameter(
            description = "US zip code (5 digits)",
            example = "10001",
            required = true
        )
        @RequestParam
        @NotBlank(message = "Zip code is required")
        @Pattern(
            regexp = "^\\d{5}$",
            message = "Zip code must be exactly 5 digits"
        )
        String zipCode
    ) {
        logger.info("Received weather request for zip code: {}", zipCode);
        
        WeatherForecast forecast = weatherService.getWeatherForecast(zipCode);
        WeatherResponse response = WeatherResponse.fromDomain(forecast);
        
        logger.info("Successfully processed weather request for zip code: {} (cached: {})", 
            zipCode, forecast.fromCache());
        
        return ResponseEntity.ok(response);
    }
}