package com.weather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO for Nominatim Geocoding API response.
 * Maps the JSON response from Nominatim to Java objects.
 */
public record NominatimResponse(
    @JsonProperty("lat") String latitude,
    @JsonProperty("lon") String longitude,
    @JsonProperty("display_name") String displayName,
    @JsonProperty("place_id") Long placeId
) {
    
    /**
     * Converts a list of Nominatim responses to the first valid location.
     * 
     * @param responses List of responses from Nominatim
     * @return The first response or null if empty
     */
    public static NominatimResponse fromList(List<NominatimResponse> responses) {
        if (responses == null || responses.isEmpty()) {
            return null;
        }
        return responses.get(0);
    }
}