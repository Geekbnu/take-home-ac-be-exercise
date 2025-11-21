# Weather Aggregation Service

A production-grade RESTful API service built with Spring Boot that provides weather forecasts for US locations based on zip codes. The service aggregates data from multiple external APIs and implements intelligent caching for optimal performance.

## 🌟 Features

- **Weather Forecast by Zip Code**: Get current weather and 7-day forecast for any US zip code
- **Intelligent Caching**: 15-minute cache TTL to minimize external API calls
- **Cache Transparency**: Explicit indicator showing if data was retrieved from cache
- **Clean Architecture**: Layered design following SOLID principles
- **Comprehensive Error Handling**: RFC 7807 Problem Details for standardized error responses
- **API Documentation**: Interactive Swagger UI for easy API exploration
- **Production-Ready**: Includes timeouts, validation, logging, and resilience patterns

## 🏗️ Architecture

The application follows Clean Architecture principles with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────┐
│                     Controller Layer                         │
│              (HTTP, Validation, OpenAPI Docs)                │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                     Service Layer                            │
│         (Business Logic, Caching, Orchestration)             │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                  Repository Layer                            │
│           (External API Clients, Data Mapping)               │
└──────────────────────┬──────────────────────────────────────┘
                       │
              ┌────────┴────────┐
              │                 │
    ┌─────────▼────────┐ ┌─────▼──────────┐
    │  Nominatim API   │ │ Open-Meteo API │
    │   (Geocoding)    │ │   (Weather)    │
    └──────────────────┘ └────────────────┘
```

### Key Components

- **Controllers**: Handle HTTP requests, validate input, map responses
- **Services**: Implement business logic and caching strategy
- **Repositories**: Abstract external API calls following Repository pattern
- **Domain Models**: Core business entities (immutable records)
- **DTOs**: Data transfer objects for API communication
- **Exception Handlers**: Global error handling with RFC 7807 Problem Details

## 🚀 Getting Started

### Prerequisites

- **Java 21** (LTS version)
- **Maven 3.8+**
- **Internet connection** (for external API calls)

### Installation

1. **Clone the repository**:
```bash
git clone <repository-url>
cd weather-aggregation-service
```

2. **Build the project**:
```bash
mvn clean package
```

3. **Run the application**:
```bash
java -jar target/weather-aggregation-service-1.0.0.jar
```

Alternatively, you can run directly with Maven:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Quick Test

Once the application is running, test it with:

```bash
curl "http://localhost:8080/api/v1/weather?zipCode=10001"
```

## 📚 API Documentation

### Interactive Swagger UI

Once the application is running, access the interactive Swagger UI at:

**`http://localhost:8080/swagger-ui.html`**

The Swagger UI provides:
- Interactive API testing interface
- Complete request/response schemas
- Example requests and responses
- Try-it-out functionality for all endpoints
- Detailed error response documentation

### OpenAPI Specification

Access the raw OpenAPI specification:
- **JSON format**: `http://localhost:8080/v3/api-docs`
- **YAML format**: `http://localhost:8080/v3/api-docs.yaml`
- **Static file**: [`openapi.yaml`](openapi.yaml)

For detailed Swagger documentation, see **[SWAGGER.md](SWAGGER.md)**

### Endpoint

**GET** `/api/v1/weather`

Retrieves weather forecast for a given US zip code.

#### Request Parameters

| Parameter | Type   | Required | Description                    | Example |
|-----------|--------|----------|--------------------------------|---------|
| zipCode   | String | Yes      | US zip code (5 digits)         | 10001   |

#### Response

```json
{
  "zipCode": "10001",
  "location": {
    "latitude": 40.7128,
    "longitude": -74.0060,
    "displayName": "New York, NY, USA"
  },
  "current": {
    "temperature": 22.5,
    "unit": "°C"
  },
  "daily": {
    "days": [
      {
        "date": "2024-01-15",
        "maxTemperature": 25.0,
        "minTemperature": 18.0,
        "unit": "°C"
      }
    ]
  },
  "retrievedAt": "2024-01-15T10:30:00",
  "cached": false
}
```

#### Response Fields

- **zipCode**: The requested zip code
- **location**: Geographic information
  - **latitude**: Latitude coordinate
  - **longitude**: Longitude coordinate
  - **displayName**: Human-readable location name
- **current**: Current weather conditions
  - **temperature**: Current temperature
  - **unit**: Temperature unit (°C or °F)
- **daily**: 7-day forecast
  - **days**: Array of daily forecasts
    - **date**: Date in ISO format
    - **maxTemperature**: Maximum temperature for the day
    - **minTemperature**: Minimum temperature for the day
    - **unit**: Temperature unit
- **retrievedAt**: Timestamp when data was retrieved
- **cached**: Boolean indicating if data came from cache

#### Status Codes

| Code | Description                                      |
|------|--------------------------------------------------|
| 200  | Success - Weather data retrieved                 |
| 400  | Bad Request - Invalid zip code format            |
| 404  | Not Found - Location not found for zip code      |
| 503  | Service Unavailable - External service error     |
| 500  | Internal Server Error - Unexpected error         |

#### Error Response Format (RFC 7807)

```json
{
  "type": "https://api.weather.com/errors/location-not-found",
  "title": "Location Not Found",
  "status": 404,
  "detail": "Location not found for zip code: 99999",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## 🔧 Configuration

Configuration is managed through `application.yml`:

```yaml
weather:
  api:
    nominatim:
      base-url: https://nominatim.openstreetmap.org
      connect-timeout: 5000
      read-timeout: 10000
    open-meteo:
      base-url: https://api.open-meteo.com
      connect-timeout: 5000
      read-timeout: 10000
  cache:
    ttl-minutes: 15
```

### Key Configuration Options

- **base-url**: External API endpoints
- **connect-timeout**: Connection timeout in milliseconds
- **read-timeout**: Read timeout in milliseconds
- **ttl-minutes**: Cache time-to-live in minutes

## 🧪 Testing

### Run Unit Tests

```bash
mvn test
```

### Run with Coverage

```bash
mvn test jacoco:report
```

Coverage report will be available at: `target/site/jacoco/index.html`

### Test Examples

```bash
# Valid zip code
curl "http://localhost:8080/api/v1/weather?zipCode=10001"

# Invalid format (should return 400)
curl "http://localhost:8080/api/v1/weather?zipCode=123"

# Non-existent zip code (should return 404)
curl "http://localhost:8080/api/v1/weather?zipCode=99999"

# Test caching - run same request twice within 15 minutes
curl "http://localhost:8080/api/v1/weather?zipCode=10001"
# Second call should return "cached": true
curl "http://localhost:8080/api/v1/weather?zipCode=10001"
```

## 🐳 Docker Support

### Build Docker Image

```bash
docker build -t weather-aggregation-service:1.0.0 .
```

### Run with Docker

```bash
docker run -p 8080:8080 weather-aggregation-service:1.0.0
```

### Docker Compose

```bash
docker-compose up
```

## 📊 Caching Strategy

The application implements a sophisticated caching mechanism:

1. **Cache Key**: Zip code
2. **TTL**: 15 minutes (configurable)
3. **Cache Provider**: Caffeine (in-memory)
4. **Cache Transparency**: Explicit `cached` field in response
5. **Cache Detection**: Service layer explicitly checks cache before external calls

### Cache Behavior

- **First Request**: Fetches from external APIs, stores in cache, returns `cached: false`
- **Subsequent Requests (within 15 min)**: Returns from cache, returns `cached: true`
- **After 15 Minutes**: Cache expires, fetches fresh data, returns `cached: false`

## 🔒 Security Considerations

- Input validation using Bean Validation
- Timeouts configured for all external API calls
- No sensitive data logged
- Rate limiting considerations for external APIs
- User-Agent header set for Nominatim API compliance

## 🛠️ Technology Stack

- **Java 21** - LTS version with modern language features
- **Spring Boot 3.2.0** - Application framework
- **Spring Web** - RESTful API support
- **Spring Cache** - Caching abstraction
- **Caffeine** - High-performance caching library
- **SpringDoc OpenAPI** - API documentation
- **JUnit 5** - Testing framework
- **Mockito** - Mocking framework
- **AssertJ** - Fluent assertions

## 📝 External APIs

### Nominatim (Geocoding)

- **Purpose**: Convert zip codes to coordinates
- **URL**: https://nominatim.openstreetmap.org
- **Documentation**: https://nominatim.org/release-docs/develop/api/Search/
- **Rate Limiting**: Be respectful, no API key required

### Open-Meteo (Weather)

- **Purpose**: Fetch weather data by coordinates
- **URL**: https://api.open-meteo.com
- **Documentation**: https://open-meteo.com/en/docs
- **Rate Limiting**: Free tier, no API key required

## 🐛 Troubleshooting

### Common Issues

1. **Port 8080 already in use**
   ```bash
   # Change port in application.yml
   server:
     port: 8081
   ```

2. **External API timeout**
   - Check internet connection
   - Increase timeout values in configuration
   - Verify external APIs are accessible

3. **Maven build fails**
   - Ensure Java 21 is installed: `java -version`
   - Clear Maven cache: `mvn clean`
   - Update dependencies: `mvn dependency:resolve`

4. **Tests fail**
   - Ensure no other instance is running
   - Check test logs for specific errors
   - Run with debug: `mvn test -X`

## 📈 Performance Considerations

- **Caching**: Reduces external API calls by ~90% for repeated requests
- **Timeouts**: Prevents thread blocking on slow external services
- **Connection Pooling**: RestClient uses connection pooling by default
- **Async Processing**: Consider for high-load scenarios

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👥 Authors

- Weather Aggregation Service Team

## 🙏 Acknowledgments

- Nominatim for geocoding services
- Open-Meteo for weather data
- Spring Boot community for excellent documentation