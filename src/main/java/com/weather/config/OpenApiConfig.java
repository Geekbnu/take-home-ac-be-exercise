package com.weather.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for API documentation.
 */
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI weatherAggregationOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Weather Aggregation Service API")
                .description("""
                    A production-grade RESTful API service that provides weather forecasts for US locations based on zip codes.
                    
                    ## Features
                    - Get current weather and 7-day forecast by zip code
                    - Intelligent caching with 15-minute TTL
                    - Cache transparency indicator in responses
                    - RFC 7807 Problem Details for errors
                    
                    ## External APIs Used
                    - **Nominatim**: Geocoding service to convert zip codes to coordinates
                    - **Open-Meteo**: Weather data provider
                    
                    ## Caching
                    Results are cached for 15 minutes. The `cached` field in the response indicates if data was retrieved from cache.
                    """)
                .version("1.0.0")
                .contact(new Contact()
                    .name("Weather Aggregation Service Team")
                    .email("support@weather-service.com")
                    .url("https://github.com/weather-service"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
                    .description("Local Development Server"),
                new Server()
                    .url("https://api.weather-service.com")
                    .description("Production Server")
            ));
    }
}