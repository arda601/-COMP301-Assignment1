# COMP 301 Assignment 1 – Maven Projects

Two independent Maven projects targeting **Java 21** and **Spring Boot 4.2.0**:

1. `parts-inventory-service` – instructor-provided working HTTP service on port 8081.
2. `vehicle-service-management-template` – student starter project on port 8080.

Both projects include Spring Web, Spring Boot DevTools, H2 Database and Lombok. The Vehicle Service project additionally includes Spring Data JPA. Docker is not required. Start Parts Inventory Service first, then Vehicle Service Management.

Run either project with `mvn spring-boot:run` from its directory.

## Charging station platform

Two additional modules, independent from the assignment projects above:

3. `station-service` – Spring Boot service on port 8082 that owns stations and charging points
   (PostgreSQL, Flyway, optimistic locking, RFC 7807 errors, Testcontainers tests).
   See [station-service/README.md](station-service/README.md).
4. `station-web` – React + Vite front end with the station listing screen.
   See [station-web/README.md](station-web/README.md).
