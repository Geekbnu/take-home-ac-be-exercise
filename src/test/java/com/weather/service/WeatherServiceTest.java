package com.weather.service;

import com.weather.domain.WeatherForecast;
import com.weather.exception.ExternalServiceException;
import com.weather.exception.LocationNotFoundException;
import com.weather.repository.GeocodingRepository;
import com.weather.repository.WeatherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCache;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WeatherService.
 * Tests caching logic, error handling, and service orchestration.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WeatherService Tests")
class WeatherServiceTest {
    
    @Mock
    private GeocodingRepository geocodingRepository;
    
    @Mock
    private WeatherRepository weatherRepository;
    
    @Mock
    private CacheManager cacheManager;
    
    private WeatherService weatherService;
    private Cache cache;
    
    @BeforeEach
    void setUp() {
        cache = new ConcurrentMapCache("weatherCache");
        when(cacheManager.getCache("weatherCache")).thenReturn(cache);
        weatherService = new WeatherService(geocodingRepository, weatherRepository, cacheManager);
    }
    
    @Test
    @DisplayName("Should fetch fresh weather data when cache is empty")
    void shouldFetchFreshDataWhenCacheEmpty() {
        // Given
        String zipCode = "10001";
        WeatherForecast.Location location = new WeatherForecast.Location(
            40.7128, -74.0060, "New York, NY, USA"
        );
        WeatherForecast.CurrentWeather current = new WeatherForecast.CurrentWeather(22.5, "°C");
        WeatherForecast.DailyForecast daily = new WeatherForecast.DailyForecast(
            List.of(new WeatherForecast.DayForecast("2024-01-15", 25.0, 18.0, "°C"))
        );
        WeatherRepository.WeatherData weatherData = new WeatherRepository.WeatherData(current, daily);
        
        when(geocodingRepository.geocodeZipCode(zipCode)).thenReturn(location);
        when(weatherRepository.getWeatherForecast(anyDouble(), anyDouble())).thenReturn(weatherData);
        
        // When
        WeatherForecast result = weatherService.getWeatherForecast(zipCode);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.zipCode()).isEqualTo(zipCode);
        assertThat(result.fromCache()).isFalse();
        assertThat(result.location()).isEqualTo(location);
        assertThat(result.current()).isEqualTo(current);
        assertThat(result.daily()).isEqualTo(daily);
        
        verify(geocodingRepository).geocodeZipCode(zipCode);
        verify(weatherRepository).getWeatherForecast(40.7128, -74.0060);
    }
    
    @Test
    @DisplayName("Should return cached data when available")
    void shouldReturnCachedDataWhenAvailable() {
        // Given
        String zipCode = "10001";
        WeatherForecast cachedForecast = new WeatherForecast(
            zipCode,
            new WeatherForecast.Location(40.7128, -74.0060, "New York, NY, USA"),
            new WeatherForecast.CurrentWeather(22.5, "°C"),
            new WeatherForecast.DailyForecast(
                List.of(new WeatherForecast.DayForecast("2024-01-15", 25.0, 18.0, "°C"))
            ),
            LocalDateTime.now(),
            false
        );
        cache.put(zipCode, cachedForecast);
        
        // When
        WeatherForecast result = weatherService.getWeatherForecast(zipCode);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.fromCache()).isTrue();
        assertThat(result.zipCode()).isEqualTo(zipCode);
        
        // Verify no external calls were made
        verify(geocodingRepository, never()).geocodeZipCode(any());
        verify(weatherRepository, never()).getWeatherForecast(anyDouble(), anyDouble());
    }
    
    @Test
    @DisplayName("Should throw LocationNotFoundException when location not found")
    void shouldThrowLocationNotFoundExceptionWhenLocationNotFound() {
        // Given
        String zipCode = "99999";
        when(geocodingRepository.geocodeZipCode(zipCode))
            .thenThrow(new LocationNotFoundException(zipCode));
        
        // When/Then
        assertThatThrownBy(() -> weatherService.getWeatherForecast(zipCode))
            .isInstanceOf(LocationNotFoundException.class)
            .hasMessageContaining(zipCode);
        
        verify(geocodingRepository).geocodeZipCode(zipCode);
        verify(weatherRepository, never()).getWeatherForecast(anyDouble(), anyDouble());
    }
    
    @Test
    @DisplayName("Should throw ExternalServiceException when geocoding fails")
    void shouldThrowExternalServiceExceptionWhenGeocodingFails() {
        // Given
        String zipCode = "10001";
        when(geocodingRepository.geocodeZipCode(zipCode))
            .thenThrow(new ExternalServiceException("Nominatim", "Service unavailable"));
        
        // When/Then
        assertThatThrownBy(() -> weatherService.getWeatherForecast(zipCode))
            .isInstanceOf(ExternalServiceException.class)
            .hasMessageContaining("Nominatim");
        
        verify(geocodingRepository).geocodeZipCode(zipCode);
        verify(weatherRepository, never()).getWeatherForecast(anyDouble(), anyDouble());
    }
    
    @Test
    @DisplayName("Should throw ExternalServiceException when weather API fails")
    void shouldThrowExternalServiceExceptionWhenWeatherApiFails() {
        // Given
        String zipCode = "10001";
        WeatherForecast.Location location = new WeatherForecast.Location(
            40.7128, -74.0060, "New York, NY, USA"
        );
        
        when(geocodingRepository.geocodeZipCode(zipCode)).thenReturn(location);
        when(weatherRepository.getWeatherForecast(anyDouble(), anyDouble()))
            .thenThrow(new ExternalServiceException("Open-Meteo", "Service unavailable"));
        
        // When/Then
        assertThatThrownBy(() -> weatherService.getWeatherForecast(zipCode))
            .isInstanceOf(ExternalServiceException.class)
            .hasMessageContaining("Open-Meteo");
        
        verify(geocodingRepository).geocodeZipCode(zipCode);
        verify(weatherRepository).getWeatherForecast(40.7128, -74.0060);
    }
    
    @Test
    @DisplayName("Should cache forecast after successful fetch")
    void shouldCacheForecastAfterSuccessfulFetch() {
        // Given
        String zipCode = "10001";
        WeatherForecast.Location location = new WeatherForecast.Location(
            40.7128, -74.0060, "New York, NY, USA"
        );
        WeatherForecast.CurrentWeather current = new WeatherForecast.CurrentWeather(22.5, "°C");
        WeatherForecast.DailyForecast daily = new WeatherForecast.DailyForecast(
            List.of(new WeatherForecast.DayForecast("2024-01-15", 25.0, 18.0, "°C"))
        );
        WeatherRepository.WeatherData weatherData = new WeatherRepository.WeatherData(current, daily);
        
        when(geocodingRepository.geocodeZipCode(zipCode)).thenReturn(location);
        when(weatherRepository.getWeatherForecast(anyDouble(), anyDouble())).thenReturn(weatherData);
        
        // When
        weatherService.getWeatherForecast(zipCode);
        
        // Then
        Cache.ValueWrapper cachedValue = cache.get(zipCode);
        assertThat(cachedValue).isNotNull();
        assertThat(cachedValue.get()).isInstanceOf(WeatherForecast.class);
        
        WeatherForecast cached = (WeatherForecast) cachedValue.get();
        assertThat(cached.zipCode()).isEqualTo(zipCode);
        assertThat(cached.fromCache()).isFalse();
    }
}