package com.weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Main application class for Weather Aggregation Service.
 * Enables caching and configuration properties scanning.
 */
@SpringBootApplication
@EnableCaching
@ConfigurationPropertiesScan
public class WeatherAggregationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeatherAggregationServiceApplication.class, args);
    }
}