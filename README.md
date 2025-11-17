# Reservation CSV API

A Spring Boot REST API for exporting flexibility reservation time-series data in CSV format with optional aggregation and OpenAPI documentation.

## Features

- Export reservation data as CSV or JSON
- Filter by date range (`from`, `to` parameters)
- Aggregate data by timestamp/asset/market combination (`total=true`)
- Automatic kW to MW conversion
- OpenAPI/Swagger UI for interactive API documentation
- Mock data initialization for testing
- Docker containerization with health checks

## Quick Start

### Prerequisites
- Java 17
- Maven 3.9+
- Docker (optional, for full stack)

### Run with Docker Compose
```bash
# Build and start services (app + PostgreSQL)
docker-compose up --build -d

# View logs
docker-compose logs -f app

# Stop services
docker-compose down
```

- **API**: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **PostgreSQL**: `localhost:5432`

### Run Locally
```bash
# Requires PostgreSQL running on localhost:5432
./mvnw spring-boot:run
```

## API Endpoints

### GET `/api/v1/flexibility/reservations/{assetId}/market/{marketId}`
Returns reservations as JSON.

**Parameters:**
- `assetId` (path, UUID): Asset identifier
- `marketId` (path, UUID): Market identifier

**Example:**
```bash
curl http://localhost:8080/api/v1/flexibility/reservations/550e8400-e29b-41d4-a716-446655440000/market/660e8400-e29b-41d4-a716-446655440000
```

### GET `/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export`
Exports reservations as CSV file.

**Parameters:**
- `assetId` (path, UUID): Asset identifier
- `marketId` (path, UUID): Market identifier
- `from` (query, optional): Start date (ISO-8601 format)
- `to` (query, optional): End date (ISO-8601 format)
- `total` (query, optional): Aggregate by total (boolean)

**Example:**
```bash
# Download CSV file
curl -o reservations.csv "http://localhost:8080/api/v1/flexibility/reservations/550e8400-e29b-41d4-a716-446655440000/market/660e8400-e29b-41d4-a716-446655440000/export?total=true"
```

## Test Data

The application initializes with 7 test records. Use these UUIDs for testing:

- **ASSET_1**: `550e8400-e29b-41d4-a716-446655440000`
- **ASSET_2**: `550e8400-e29b-41d4-a716-446655440001`
- **MARKET_1**: `660e8400-e29b-41d4-a716-446655440000`
- **MARKET_2**: `660e8400-e29b-41d4-a716-446655440001`

## CSV Format

### Header
```
timestamp,assetId,marketId,positiveBidId,negativeBidId,positiveValue,positiveCapacityPrice,positiveEnergyPrice,negativeValue,negativeCapacityPrice,negativeEnergyPrice,updatedAt
```

### Aggregation Notes
When `total=true`:
- Records are grouped by `(timestamp, assetId, marketId)`
- `positiveValue` and `negativeValue` are summed
- Bid IDs and price fields are omitted
- All power values are converted from kW to MW

## Development

### Build
```bash
./mvnw clean package
```

### Test
```bash
./mvnw test
```

### Tech Stack
- **Java 17** - Runtime
- **Spring Boot 3.5.7** - Framework
- **Spring Data JPA** - Data access
- **PostgreSQL** - Production database
- **H2** - Test database
- **OpenCSV** - CSV generation
- **OpenAPI/Swagger** - API documentation
- **Docker** - Containerization

## Architecture

```
Controller → Service → Repository → Database
                ↓
           CsvService (aggregation logic)
```

- **ReservationController**: HTTP endpoints, validation
- **ReservationService**: Business logic, data filtering
- **CsvService**: CSV generation with aggregation
- **DataInitializer**: Seeds test data on startup
