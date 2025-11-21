package com.weather.service;

import com.weather.domain.WeatherForecast;
import com.weather.repository.GeocodingRepository;
import com.weather.repository.WeatherRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service layer for weather forecast operations.
 * Implements caching logic and orchestrates calls to repositories.
 */
@Service
public class WeatherService {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);
    private static final String CACHE_NAME = "weatherCache";
    
    private final GeocodingRepository geocodingRepository;
    private final WeatherRepository weatherRepository;
    private final CacheManager cacheManager;
    
    public WeatherService(
            GeocodingRepository geocodingRepository,
            WeatherRepository weatherRepository,
            CacheManager cacheManager) {
        this.geocodingRepository = geocodingRepository;
        this.weatherRepository = weatherRepository;
        this.cacheManager = cacheManager;
    }
    
    /**
     * Gets weather forecast for a given zip code.
     * Implements caching with explicit cache hit detection.
     * 
     * @param zipCode The zip code to get weather for
     * @return WeatherForecast with cache indicator
     */
    public WeatherForecast getWeatherForecast(String zipCode) {
        logger.info("Processing weather request for zip code: {}", zipCode);
        
        // Check cache first
        Cache cache = cacheManager.getCache(CACHE_NAME);
        if (cache != null) {
            Cache.ValueWrapper cachedValue = cache.get(zipCode);
            if (cachedValue != null) {
                logger.info("Cache hit for zip code: {}", zipCode);
                WeatherForecast cached = (WeatherForecast) cachedValue.get();
                // Return cached data with fromCache flag set to true
                return new WeatherForecast(
                    cached.zipCode(),
                    cached.location(),
                    cached.current(),
                    cached.daily(),
                    cached.retrievedAt(),
                    true  // Explicitly mark as from cache
                );
            }
        }
        
        logger.info("Cache miss for zip code: {}. Fetching fresh data.", zipCode);
        
        // Step 1: Geocode the zip code to get coordinates
        WeatherForecast.Location location = geocodingRepository.geocodeZipCode(zipCode);
        
        // Step 2: Get weather data using coordinates
        WeatherRepository.WeatherData weatherData = weatherRepository.getWeatherForecast(
            location.latitude(),
            location.longitude()
        );
        
        // Step 3: Build the complete forecast
        WeatherForecast forecast = new WeatherForecast(
            zipCode,
            location,
            weatherData.current(),
            weatherData.daily(),
            LocalDateTime.now(),
            false  // Fresh data, not from cache
        );
        
        // Step 4: Store in cache
        if (cache != null) {
            cache.put(zipCode, forecast);
            logger.debug("Stored forecast in cache for zip code: {}", zipCode);
        }
        
        return forecast;
    }
}