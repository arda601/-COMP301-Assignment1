# station-service

Spring Boot service that owns charging stations and their charging points. It exposes a public,
read-only station API (through the API gateway) and one internal endpoint that the reservation
service uses to reserve a charging point.

- Java 21, Spring Boot 4.2, Spring Data JPA, PostgreSQL
- Schema managed by Flyway (decision D6)
- Optimistic locking with `@Version` on charging points (decision D2)
- Errors returned as RFC 7807 problem details (`application/problem+json`)
- Unit tests + Testcontainers database tests (milestone M4)
- Port: **8082**

## Data model

```
Station 1 ──── * ChargingPoint
```

| Station     | Type          | Notes                     |
|-------------|---------------|---------------------------|
| `id`        | bigint        | identity                  |
| `name`      | varchar(150)  |                           |
| `city`      | varchar(100)  | filtered case-insensitive |
| `address`   | varchar(255)  |                           |
| `latitude`  | numeric(9,6)  | location                  |
| `longitude` | numeric(9,6)  | location                  |

| ChargingPoint    | Type         | Notes                                              |
|------------------|--------------|----------------------------------------------------|
| `id`             | bigint       | identity                                           |
| `station_id`     | bigint       | FK → station                                       |
| `label`          | varchar(20)  | unique per station, e.g. `A1`                      |
| `connector_type` | varchar(20)  | `TYPE2`, `CCS`, `CHADEMO`                          |
| `power_kw`       | numeric(6,2) |                                                    |
| `status`         | varchar(20)  | `AVAILABLE`, `RESERVED`, `OCCUPIED`, `OUT_OF_SERVICE` |
| `price_per_kwh`  | numeric(8,2) | Turkish lira (TRY)                                 |
| `version`        | bigint       | optimistic locking (D2)                            |

Migrations live in `src/main/resources/db/migration`:

- `V1__create_station_tables.sql` – tables, constraints, indexes
- `V2__insert_sample_stations.sql` – sample data

> **Sample data is fictional.** The 8 stations and 17 charging points inserted by `V2` are made up
> for development and demos. Names, addresses, prices and statuses do not describe any real
> operator or location; coordinates are only approximate district positions.

Hibernate runs with `ddl-auto=validate`: it never changes the schema, it only checks that the
entities match the Flyway migrations. Any schema change must be a new `V3__...sql` file.

## Running locally

1. Start PostgreSQL and create the database:

   ```bash
   docker run -d --name station-db -p 5432:5432 \
     -e POSTGRES_DB=station_db -e POSTGRES_USER=station -e POSTGRES_PASSWORD=station \
     postgres:16-alpine
   ```

2. Start the service (Flyway runs the migrations on startup):

   ```bash
   cd station-service
   mvn spring-boot:run
   ```

Connection settings can be overridden with `STATION_DB_URL`, `STATION_DB_USERNAME`,
`STATION_DB_PASSWORD` and `SERVER_PORT`.

## Public API (through the gateway)

### `GET /api/stations`

Lists stations, sorted by city and name. All query parameters are optional and can be combined.

| Parameter       | Example    | Meaning                                                              |
|-----------------|------------|----------------------------------------------------------------------|
| `city`          | `istanbul` | City name, case-insensitive exact match                              |
| `connectorType` | `CCS`      | Station has at least one point with this connector                   |
| `available`     | `true`     | `true`: at least one AVAILABLE point (of `connectorType`, if given); `false`: none |

```bash
curl "http://localhost:8082/api/stations?city=Istanbul&connectorType=CCS&available=true"
```

```json
[
  {
    "id": 1,
    "name": "Sample Station Kadikoy",
    "city": "Istanbul",
    "address": "Sample Street 1, Kadikoy",
    "latitude": 40.990200,
    "longitude": 29.029100,
    "totalPoints": 3,
    "availablePoints": 2,
    "connectorTypes": ["TYPE2", "CCS"],
    "maxPowerKw": 120.00,
    "minPricePerKwh": 8.50
  }
]
```

### `GET /api/stations/{stationId}`

Station with all charging points (ordered by label). 404 if the station does not exist.

### `GET /api/charging-points/{pointId}`

```json
{
  "id": 3,
  "stationId": 1,
  "stationName": "Sample Station Kadikoy",
  "label": "B1",
  "connectorType": "CCS",
  "powerKw": 120.00,
  "status": "AVAILABLE",
  "pricePerKwh": 12.90,
  "version": 0
}
```

## Internal API (NOT routed through the gateway)

### `POST /internal/charging-points/{pointId}/reservation`

Used only by the reservation service, which calls station-service directly
(e.g. `http://station-service:8082`). The API gateway must not expose `/internal/**`.

No request body. On success the point becomes `RESERVED`.

| Status | When                                                    | Body                              |
|--------|---------------------------------------------------------|-----------------------------------|
| 200    | Point reserved                                          | Charging point (status, new `version`) |
| 404    | Point does not exist                                    | Problem detail                    |
| 409    | Point is not `AVAILABLE` (reserved, occupied, out of service) | Problem detail, `type` = `/problems/charging-point-unavailable` |
| 409    | Another request changed the point at the same time (optimistic lock) | Problem detail, `type` = `/problems/concurrent-update` |

Concurrency: the update is executed as `UPDATE ... WHERE id = ? AND version = ?`. When two
requests reserve the same point at the same time, exactly one succeeds and the other gets 409.
Both 409 cases mean "this point cannot be reserved now"; the caller should not retry blindly.

## Error format (RFC 7807)

Every error is returned as `application/problem+json`:

```json
{
  "type": "/problems/charging-point-unavailable",
  "title": "Charging point is not available",
  "status": 409,
  "detail": "Charging point 3 cannot be reserved because its status is RESERVED",
  "instance": "/internal/charging-points/3/reservation",
  "pointId": 3,
  "currentStatus": "RESERVED"
}
```

| `type`                                | Status |
|---------------------------------------|--------|
| `/problems/resource-not-found`        | 404    |
| `/problems/charging-point-unavailable`| 409    |
| `/problems/concurrent-update`         | 409    |
| `/problems/internal-error`            | 500    |
| `about:blank` (Spring MVC errors, e.g. invalid `connectorType`) | 400 / 404 / 405 |

## Tests

```bash
mvn test     # unit tests only (no database, no Docker)
mvn verify   # unit tests + database tests with Testcontainers (needs Docker)
```

- **Unit tests** (`*Test`): domain rules, response mapping, reservation service with Mockito,
  controllers and error handling with standalone MockMvc.
- **Database tests** (`*IT`): start `postgres:16-alpine` with Testcontainers, run the real Flyway
  migrations, and test the filters, the reservation endpoint, stale-version rejection and
  concurrent reservations. They are skipped automatically when Docker is not available.
