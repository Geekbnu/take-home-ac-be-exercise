package com.weather.repository;

import com.weather.domain.WeatherForecast;
import com.weather.dto.OpenMeteoResponse;
import com.weather.exception.ExternalServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of WeatherRepository using Open-Meteo API.
 */
@Repository
public class OpenMeteoWeatherRepository implements WeatherRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(OpenMeteoWeatherRepository.class);
    
    private final RestClient openMeteoRestClient;
    
    public OpenMeteoWeatherRepository(@Qualifier("openMeteoRestClient") RestClient openMeteoRestClient) {
        this.openMeteoRestClient = openMeteoRestClient;
    }
    
    @Override
    public WeatherData getWeatherForecast(double latitude, double longitude) {
        logger.debug("Fetching weather forecast for coordinates: {}, {}", latitude, longitude);
        
        try {
            OpenMeteoResponse response = openMeteoRestClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/v1/forecast")
                    .queryParam("latitude", latitude)
                    .queryParam("longitude", longitude)
                    .queryParam("current", "temperature_2m")
                    .queryParam("daily", "temperature_2m_max,temperature_2m_min")
                    .queryParam("timezone", "auto")
                    .queryParam("forecast_days", 7)
                    .build())
                .retrieve()
                .body(OpenMeteoResponse.class);
            
            if (response == null) {
                throw new ExternalServiceException("Open-Meteo", "Empty response received");
            }
            
            logger.debug("Successfully fetched weather data for coordinates: {}, {}", latitude, longitude);
            
            return mapToWeatherData(response);
            
        } catch (Exception e) {
            logger.error("Error calling Open-Meteo API for coordinates: {}, {}", latitude, longitude, e);
            throw new ExternalServiceException("Open-Meteo", "Failed to fetch weather data", e);
        }
    }
    
    private WeatherData mapToWeatherData(OpenMeteoResponse response) {
        // Map current weather
        WeatherForecast.CurrentWeather current = new WeatherForecast.CurrentWeather(
            response.current().temperature(),
            response.currentUnits().temperature()
        );
        
        // Map daily forecast
        List<WeatherForecast.DayForecast> days = new ArrayList<>();
        OpenMeteoResponse.DailyWeather daily = response.daily();
        
        for (int i = 0; i < daily.time().size(); i++) {
            days.add(new WeatherForecast.DayForecast(
                daily.time().get(i),
                daily.temperatureMax().get(i),
                daily.temperatureMin().get(i),
                response.dailyUnits().temperatureMax()
            ));
        }
        
        WeatherForecast.DailyForecast dailyForecast = new WeatherForecast.DailyForecast(days);
        
        return new WeatherData(current, dailyForecast);
    }
}