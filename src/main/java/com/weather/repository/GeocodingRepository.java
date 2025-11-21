package com.weather.repository;

import com.weather.domain.WeatherForecast;

/**
 * Repository interface for geocoding operations.
 * Follows the Repository pattern to abstract external API calls.
 */
public interface GeocodingRepository {
    
    /**
     * Resolves a zip code to geographic coordinates.
     * 
     * @param zipCode The zip code to geocode
     * @return Location information including coordinates
     * @throws com.weather.exception.LocationNotFoundException if location not found
     * @throws com.weather.exception.ExternalServiceException if service call fails
     */
    WeatherForecast.Location geocodeZipCode(String zipCode);
}