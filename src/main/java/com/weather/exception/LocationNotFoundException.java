package com.weather.exception;

/**
 * Exception thrown when a location cannot be found for the given zip code.
 */
public class LocationNotFoundException extends RuntimeException {
    
    public LocationNotFoundException(String zipCode) {
        super("Location not found for zip code: " + zipCode);
    }
    
    public LocationNotFoundException(String zipCode, Throwable cause) {
        super("Location not found for zip code: " + zipCode, cause);
    }
}