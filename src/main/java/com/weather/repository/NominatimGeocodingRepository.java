package com.weather.repository;

import com.weather.domain.WeatherForecast;
import com.weather.dto.NominatimResponse;
import com.weather.exception.ExternalServiceException;
import com.weather.exception.LocationNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Implementation of GeocodingRepository using Nominatim API.
 */
@Repository
public class NominatimGeocodingRepository implements GeocodingRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(NominatimGeocodingRepository.class);
    
    private final RestClient nominatimRestClient;
    
    public NominatimGeocodingRepository(@Qualifier("nominatimRestClient") RestClient nominatimRestClient) {
        this.nominatimRestClient = nominatimRestClient;
    }
    
    @Override
    public WeatherForecast.Location geocodeZipCode(String zipCode) {
        logger.debug("Geocoding zip code: {}", zipCode);
        
        try {
            List<NominatimResponse> responses = nominatimRestClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/search")
                    .queryParam("postalcode", zipCode)
                    .queryParam("format", "json")
                    .queryParam("limit", 1)
                    .queryParam("countrycodes", "us")
                    .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<NominatimResponse>>() {});
            
            if (responses == null || responses.isEmpty()) {
                logger.warn("No location found for zip code: {}", zipCode);
                throw new LocationNotFoundException(zipCode);
            }
            
            NominatimResponse response = responses.get(0);
            logger.debug("Successfully geocoded zip code {} to coordinates: {}, {}", 
                zipCode, response.latitude(), response.longitude());
            
            return new WeatherForecast.Location(
                Double.parseDouble(response.latitude()),
                Double.parseDouble(response.longitude()),
                response.displayName()
            );
            
        } catch (LocationNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error calling Nominatim API for zip code: {}", zipCode, e);
            throw new ExternalServiceException("Nominatim", "Failed to geocode zip code", e);
        }
    }
}