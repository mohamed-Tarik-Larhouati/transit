# TransitFlow — Transport Management Platform

An improved version of the supplied Spring Boot / React project, with distinct passenger, driver and administrator workflows. This is a local-development MVP, not a certified production system.

## Start on Windows, Linux or macOS

Requirements: Docker Desktop (or Docker Engine with Compose), Python 3, and internet access to download Maven, npm and container dependencies.

From the directory containing this README:

```bash
python scripts/setup_env.py
docker compose up --build -d
docker compose logs -f
```

On Linux/macOS substitute `python3` if necessary. Wait until all services start; press Ctrl+C to stop following logs (the containers keep running).

- Open **http://localhost:5173**.
- Admin console: **http://localhost:5173/admin/login**.
- Administrator email and randomly generated password are in the local **.env** file. Keep the file private. No default password is shipped.
- The gateway, service databases, Redis and internal service ports remain on the Compose network. The UI is exposed only on loopback.

Optional: seed one sample route, vehicle, driver and tomorrow's scheduled journey.

```bash
python scripts/seed_demo.py
```

The seed is intended for an empty database; if interrupted, remove partial demo data manually through the UI or reset the **local disposable environment**.

## Full workflow

### Administrator
1. Sign in with the generated credentials.
2. Create at least two **Stations**, then a **Line** and add its ordered stations.
3. Create a **Schedule** with dates, operating days, departure window and frequency.
4. In **Trips**, generate journeys for a selected date with a duration per segment.
5. Add a driver and a vehicle, then use **Assignments** to pair them with a scheduled trip.
6. Review counts on the dashboard. Schedule edits are blocked after trips exist; create a replacement schedule instead.

### Passenger
1. Register and sign in (or search first).
2. Choose origin, destination and travel date.
3. Select a journey with an assigned vehicle, choose live available seats, and confirm.
4. View QR ticket references, print tickets and cancel before the journey starts. Fares are calculated on the server using the configured MAD amount per actual route segment.
5. Payment is **at boarding**; no card processing or payment gateway is included.

### Driver
1. Sign in with an account created by an administrator.
2. See only your assigned journeys.
3. Mark an assigned trip delayed, in progress or completed. Enter a ticket reference (or use a keyboard-emulating QR scanner) to check in passengers after starting the assigned trip.

## Architecture

- React + TypeScript + Vite frontend; Nginx reverse proxy
- Spring Cloud Gateway MVC
- Auth Service (PostgreSQL and Redis)
- Transport Service (PostgreSQL; includes booking to keep seat allocation and trip state in one transaction)
- Java 21, Spring Boot 4.0.2 aligned across services
- PostgreSQL 17 Flyway migrations, Redis-backed 15-minute access tokens and RBAC
- Database exclusion constraints protect vehicle/driver time intervals and seat segment overlaps
- Authenticated write actions logged without request bodies or tokens

## Important design choices

- Booking resides inside Transport Service instead of a fourth microservice to share the database transaction and locking with trip/vehicle state.
- Reservations are confirmed immediately and support reuse of the same seat on non-overlapping route segments. No payment provider, refresh token or automatic email is included.
- JWTs are issued and validated with an environment-provided shared signing secret. Browser sessions use sessionStorage, appropriate for this local demo; a hardened production deployment should use a carefully designed BFF/secure cookie or equivalent threat-modelled session design.
- The system supports same-day direct journeys. Connections, overnight trips, GPS, MFA, external identity providers, automatic camera QR scanning, and production-grade audit retention are future work.
- The admin bootstrap creates a user only if the email is absent; modifying .env later does **not** reset an existing account's password.
- Demo data is illustrative, not a real carrier timetable.

## API overview (through the frontend reverse proxy)

| Endpoint | Methods/role |
|---|---|
| /api/auth/register, /login | POST, public |
| /api/auth/validate, /logout | GET / POST, authenticated |
| /api/auth/drivers | GET, POST, PUT, PATCH, admin |
| /api/v1/public/stations | GET, public |
| /api/v1/itineraries/search | GET, public; station UUIDs, travelDate |
| /api/v1/public/trips/{id}/seats | GET, public; originStationId, destinationStationId |
| /api/v1/bookings | GET, POST, passenger |
| /api/v1/bookings/{id}/cancel | PATCH, ticket owner |
| /api/v1/driver/assignments | GET, driver |
| /api/v1/driver/trips/{id}/status | PATCH, assigned driver |
| /api/v1/driver/tickets/{id}/check-in | POST, assigned driver |
| /api/v1/lines, /stations, /vehicles, /schedules, /trips, /assignments | management endpoints, admin |
| /api/v1/trips/generate | POST, admin |

## Testing

```bash
cd auth-service
./mvnw test
cd ../transport-service
./mvnw test
cd ../frontend
npm install
npm run typecheck
npm run build
```

On Windows use `mvnw.cmd test`. CI performs the corresponding Maven and frontend checks. The included unit tests cover hashing, secret length, schedule date validation and trip state transitions.

**Validation status:** see VALIDATION.md. This package is source code, not a prebuilt application. Docker, Maven dependency downloads and full integration tests must be run on a machine with network access. Verify the flow above against a clean database before relying on it.

## Stop

```bash
docker compose down
```

This retains databases and Redis volumes. For a disposable local demo only, `docker compose down -v` also deletes all persistent data.

For production: add TLS, asymmetric signing/key rotation or external IdP, secure deployment secret management, stronger rate-limiting and availability planning, backups/restore tests, full security and concurrency integration tests, observability, explicit privacy retention rules, and dependency review before exposing the application beyond localhost.

## Migrating from the older ZIP

Use a fresh database for this revision. Existing databases from the original project may not match the Flyway schema; take a backup and design/test an explicit migration instead of reusing or deleting live data. Rotate any credentials that were previously included in the uploaded archive.
"# transit" 
