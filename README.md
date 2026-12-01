# AzurSky

Live air traffic tracker for the Côte d'Azur. The app collects aircraft positions
around Nice airport from the OpenSky Network API, stores them in PostgreSQL and
exposes them through a REST API. A map frontend and traffic statistics are next.

Work in progress.

## Stack

- Java 21, Spring Boot 4, Spring Data JPA, Flyway
- PostgreSQL (PostGIS image)
- OpenSky Network REST API
- Docker Compose, GitHub Actions

## Running locally

You need JDK 21, Maven and Docker.

```bash
docker compose up -d
cd backend
mvn spring-boot:run
```

The app works without OpenSky credentials, but with a low daily request limit.
To use your own API client, copy `.env.example` to `.env` and fill it in.

- Health check: http://localhost:8080/actuator/health
- Aircraft seen in the last 15 minutes: http://localhost:8080/api/positions/latest

Tests: `cd backend && mvn test`
