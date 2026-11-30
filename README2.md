# COMP301 – Assignment 1

## Smart Vehicle Service & Parts Reservation Platform

### Project Overview

A Spring Boot application for managing customers, vehicles and service appointments using synchronous communication between microservices.

### Technologies

- Java 21
- Spring Boot
- Maven
- Spring Data JPA
- H2 Database
- Spring RestClient
- JPQL and Named Queries

### Architecture

- Controller Layer
- Service Layer
- Repository Layer
- Entity Layer
- Remote Client Layer
- DTO Layer
- Global Exception Handling

### Running the Applications

Requirements: Java 21 and Maven.

First, start the Parts Inventory Service:

```bash
cd parts-inventory-service
mvn spring-boot:run
```

Then, open a separate terminal and start the Vehicle Service Management application:

```bash
cd vehicle-service-management-template
mvn spring-boot:run
```

- Parts Inventory Service: http://localhost:8081
- Vehicle Service Management: http://localhost:8080

### API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/customers | Register a customer |
| POST | /api/customers/{id}/vehicles | Register a vehicle |
| GET | /api/customers/{id}/vehicles | List customer vehicles |
| POST | /api/appointments | Create an appointment |
| GET | /api/appointments/{id} | Retrieve appointment details |
| GET | /api/customers/{id}/appointments | List customer appointments |
| GET | /api/vehicles/{id}/appointments | List vehicle appointments |
| GET | /api/customers/{id}/appointments/total | Calculate total appointment value |

### Error Handling

| HTTP Status | Description |
|---|---|
| 400 | Invalid request data |
| 404 | Resource not found |
| 409 | Insufficient part availability |
| 503 | Parts Inventory Service unavailable |

### Testing

Register a customer:

```bash
curl -X POST http://localhost:8080/api/customers -H "Content-Type: application/json" -d '{"fullName":"Test Customer","email":"test@example.com","phone":"5551234567"}'
```

Register a vehicle:

```bash
curl -X POST http://localhost:8080/api/customers/1/vehicles -H "Content-Type: application/json" -d '{"plateNumber":"34ABC123","brand":"Audi","model":"A4","productionYear":2024}'
```

Create an appointment:

```bash
curl -X POST http://localhost:8080/api/appointments -H "Content-Type: application/json" -d '{"customerId":1,"vehicleId":1,"appointmentDate":"2026-12-15","items":[{"description":"Oil filter replacement","partId":101,"quantity":2}]}'
```

Expected estimated total: 500.00.

Use the actual customer and vehicle IDs returned by the registration endpoints.