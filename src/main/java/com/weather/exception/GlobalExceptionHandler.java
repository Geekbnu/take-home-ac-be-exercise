package com.weather.exception;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.net.URI;
import java.time.Instant;

/**
 * Global exception handler for the application.
 * Returns RFC 7807 Problem Details for all exceptions.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * Handles LocationNotFoundException.
     */
    @ExceptionHandler(LocationNotFoundException.class)
    public ProblemDetail handleLocationNotFoundException(
            LocationNotFoundException ex,
            WebRequest request) {
        logger.warn("Location not found: {}", ex.getMessage());
        
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            ex.getMessage()
        );
        problemDetail.setTitle("Location Not Found");
        problemDetail.setType(URI.create("https://api.weather.com/errors/location-not-found"));
        problemDetail.setProperty("timestamp", Instant.now());
        
        return problemDetail;
    }
    
    /**
     * Handles ExternalServiceException.
     */
    @ExceptionHandler(ExternalServiceException.class)
    public ProblemDetail handleExternalServiceException(
            ExternalServiceException ex,
            WebRequest request) {
        logger.error("External service error: {}", ex.getMessage(), ex);
        
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Unable to retrieve weather data. Please try again later."
        );
        problemDetail.setTitle("External Service Error");
        problemDetail.setType(URI.create("https://api.weather.com/errors/external-service"));
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("originalError", ex.getMessage());
        
        return problemDetail;
    }
    
    /**
     * Handles validation errors (ConstraintViolationException).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolationException(
            ConstraintViolationException ex,
            WebRequest request) {
        logger.warn("Validation error: {}", ex.getMessage());
        
        String violations = ex.getConstraintViolations().stream()
            .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
            .reduce((a, b) -> a + "; " + b)
            .orElse("Invalid input");
        
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            violations
        );
        problemDetail.setTitle("Validation Error");
        problemDetail.setType(URI.create("https://api.weather.com/errors/validation"));
        problemDetail.setProperty("timestamp", Instant.now());
        
        return problemDetail;
    }
    
    /**
     * Handles all other unexpected exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(
            Exception ex,
            WebRequest request) {
        logger.error("Unexpected error occurred", ex);
        
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred. Please try again later."
        );
        problemDetail.setTitle("Internal Server Error");
        problemDetail.setType(URI.create("https://api.weather.com/errors/internal"));
        problemDetail.setProperty("timestamp", Instant.now());
        
        return problemDetail;
    }
}