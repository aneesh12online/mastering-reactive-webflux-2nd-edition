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
| `ch07-service` | 7. The service layer |
| `ch08-transactions` | 8. Transactions and concurrency |
| `ch09-nosql` | 9. MongoDB and Redis |
| `ch10-security` | 10. Reactive Spring Security |
| `ch11-jwt` | 11. JWT and authorization |
| `ch12-clients` | 12. Calling other services |
| `ch13-resilience` | 13. Resilience and backpressure |
| `ch14-realtime` | 14. SSE, WebSockets and Sinks |
| `ch15-rsocket` | 15. RSocket |
| `ch17-observability` | 17. Observability and production |
| `seatflow` | The finished application |

Chapter 16 (testing) draws on the tests inside all the modules.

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
