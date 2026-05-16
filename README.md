# rideshare-backend-poc

A simple multi-service backend architecture implementing a real-time driver matching engine using **Spring Boot**, **Apache Kafka**, **Redis**, and **PostgreSQL**. This project serves as a proof of concept (PoC) for handling location tracking and asynchronous event-driven service orchestration.


## Architectural Overview

The project is structured as Maven monorepo consisting of three specialized microservices:

1. **`location-service`**: Processes and updates real-time geographical coordinates from active drivers using rest api.

2. **`matching-service`**: Core algorithmic layer that matches available drivers with requesting passengers using redis geo 
operations.

3. **`ride-service`**: Manages the complete lifecycle of a ride (request, creation, acceptance, and completion) and handles state persistence.

## How to Run the Project

### Prerequisites

Ensure you have the following installed locally:

- **Java 17** or higher
- **Docker & Docker Compose**
- Maven (Optional, as the project includes the `./mvnw` wrapper)


### Step 1: Spin Up Infrastructure Services

Launch the background dependencies (`PostgreSQL`, `Kafka`, and `Redis`) using Docker Compose from the project root:
```bash
docker compose up -d
```
 
### Step 2: Run the Microservices

Start each service using the Spring Boot plugin by targeting the individual directories. Open separate terminal windows for each service:
```bash
# Run Location Service
cd location-service
./mvnw spring-boot:run

# Run Matching Service
cd matching-service
./mvnw spring-boot:run

# Run Ride Service
cd ride-service
./mvnw spring-boot:run
```