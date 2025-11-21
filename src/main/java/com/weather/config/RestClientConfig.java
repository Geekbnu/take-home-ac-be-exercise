package com.weather.config;

import org.springframework.boot.web.client.ClientHttpRequestFactories;
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Configuration for RestClient beans used to communicate with external APIs.
 */
@Configuration
public class RestClientConfig {

    /**
     * RestClient for Nominatim Geocoding API.
     */
    @Bean
    public RestClient nominatimRestClient(WeatherApiProperties properties) {
        var nominatimConfig = properties.nominatim();
        
        var settings = ClientHttpRequestFactorySettings.DEFAULTS
            .withConnectTimeout(Duration.ofMillis(nominatimConfig.connectTimeout()))
            .withReadTimeout(Duration.ofMillis(nominatimConfig.readTimeout()));
        
        return RestClient.builder()
            .baseUrl(nominatimConfig.baseUrl())
            .requestFactory(ClientHttpRequestFactories.get(settings))
            .defaultHeader("User-Agent", "WeatherAggregationService/1.0")
            .build();
    }

    /**
     * RestClient for Open-Meteo Weather API.
     */
    @Bean
    public RestClient openMeteoRestClient(WeatherApiProperties properties) {
        var openMeteoConfig = properties.openMeteo();
        
        var settings = ClientHttpRequestFactorySettings.DEFAULTS
            .withConnectTimeout(Duration.ofMillis(openMeteoConfig.connectTimeout()))
            .withReadTimeout(Duration.ofMillis(openMeteoConfig.readTimeout()));
        
        return RestClient.builder()
            .baseUrl(openMeteoConfig.baseUrl())
            .requestFactory(ClientHttpRequestFactories.get(settings))
            .build();
    }
}