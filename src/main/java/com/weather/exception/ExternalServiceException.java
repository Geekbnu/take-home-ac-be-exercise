package com.weather.exception;

/**
 * Exception thrown when an external service call fails.
 */
public class ExternalServiceException extends RuntimeException {
    
    public ExternalServiceException(String service, String message) {
        super("External service error [" + service + "]: " + message);
    }
    
    public ExternalServiceException(String service, String message, Throwable cause) {
        super("External service error [" + service + "]: " + message, cause);
    }
}