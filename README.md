# Reactive Applications with Spring WebFlux, 2nd edition

Companion code for the book by Aneesh Kumar.

**Stack:** Java 21, Spring Boot 4.2, Spring Framework 7.1,
Spring Security 7.2, Project Reactor, R2DBC.

## Prerequisites

- JDK 21
- Docker (optional: only for PostgreSQL and two Testcontainers tests,
  which are skipped when Docker is not running)

## Build and test everything

```bash
./mvnw verify
```

On Windows use `mvnw.cmd verify`.

## Run one module

```bash
./mvnw -pl ch04-web spring-boot:run
```

## Chapter to module map

| Module | Chapter |
|--------|---------|
| `ch02-reactor` | 2. Project Reactor |
| `ch03-first-service` | 3. Your first WebFlux service |
| `ch04-web` | 4. Controllers and functional endpoints |
| `ch05-errors-versioning` | 5. Validation, errors, API versioning |
| `ch06-r2dbc` | 6. Data access with R2DBC |
| `ch07-transactions` | 7. Transactions and concurrency |
| `ch08-security` | 8. Reactive Spring Security |
| `ch09-jwt` | 9. JWT and authorization |
| `ch10-clients` | 10. Calling other services |
| `ch11-resilience` | 11. Resilience and backpressure |
| `ch12-realtime` | 12. SSE, WebSockets and Sinks |
| `ch14-observability` | 14. Observability and production |
| `seatflow` | The finished application |

Chapter 13 (testing) draws on the tests inside all the modules.

## The SeatFlow application

```bash
./mvnw -pl seatflow spring-boot:run
```

It starts on port 8080 with an in-memory database and a fake payment
provider. Open `http://localhost:8080/index.html` to watch seats change.
Set `SEATFLOW_ADMIN_PASSWORD` to create an `admin` account.

The settings in `application.yaml` are for development. In any shared
environment set `SEATFLOW_JWT_SECRET` (32 bytes or more) and turn
`seatflow.fake-payments` off.

With PostgreSQL and Docker (copy `.env.example` to `seatflow/.env`
and change both values first):

```bash
./mvnw -pl seatflow -am package
cd seatflow
docker compose up --build
```

## License

MIT
