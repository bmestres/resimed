# ResiMed

ResiMed lets Care Homes and family Referents see the medical appointments of Residents,
received automatically from the hospitals and clinics (origins) that schedule them.

## How it works

- An origin sends an appointment over HTTP. It appears in the Care Home's agenda, which covers all its
  Residents, and in the agenda of the Resident's Referent.
- A Resident has at most one Referent: a relative, a legal representative or the Resident themselves.
  A Referent with several Residents chooses one at a time.
- Appointments are accepted only through a connection between the Resident and the origin, authorized by
  whoever holds the rights to the data: the Resident or their legal representative
  ([ADR 0004](appointments-app/docs/adr/0004-connection-and-data-rights.md)).
- Staff can add appointments by hand for every Resident, with or without a connection or a Referent.

The MVP includes staff, Residents, Referents and origins. The origins are mocks, as real hospitals cannot be connected.

This repository contains the backend API: `appointments-app`.

## Tech stack

Java 25 · Spring Boot 4 · Spring Security (JWT resource server) · PostgreSQL · Flyway ·
JUnit 5 · Testcontainers · Maven

Architecture: hexagonal, package-by-feature. Decisions are recorded in [`docs/adr`](appointments-app/docs/adr).

## Prerequisites

- JDK 25
- Docker (running)

Maven is not required; the project includes the Maven wrapper (`./mvnw`).

## Run locally

```bash
cd appointments-app
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

The `dev` profile uses Spring Boot's Docker Compose support: it starts PostgreSQL from
`docker-compose.yaml` (exposed on port `5433`), connects to it and runs the Flyway migrations.
No manual database setup is needed.

The API listens on `http://localhost:8080`. No endpoints are public yet, so any request
returns `401` with an RFC 7807 body:

```bash
curl -i http://localhost:8080/any/path
```

```json
{"detail":"Authentication required","status":401,"title":"Unauthorized"}
```

### Configuration

| Variable              | Required      | Description                                                                               |
|-----------------------|---------------|-------------------------------------------------------------------------------------------|
| `KEYCLOAK_ISSUER_URI` | outside `dev` | URL of the Keycloak realm the API trusts, e.g. `https://<keycloak-host>/realms/resimed`. |

The `dev` and `test` profiles point to the local Keycloak. Real secrets are never committed.

## Run the tests

```bash
cd appointments-app
./mvnw test
```

Integration tests start a PostgreSQL container with Testcontainers, so Docker must be running.

Run a single test class:

```bash
./mvnw test -Dtest=SecurityConfigTest
```
