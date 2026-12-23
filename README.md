# FleetTrack

A vehicle fleet management backend built with Spring Boot. It manages vehicles, drivers and maintenance history, streams live vehicle locations over WebSocket, sends real-time alerts and generates PDF reports.

## Features

- **JWT authentication** with two roles: `ADMIN` and `FLEET_MANAGER`
- **Vehicle and driver management** with driver assignment, filtering, search, sorting and pagination
- **Maintenance history** with a status flow: `SCHEDULED → IN_PROGRESS → COMPLETED`
- **Live location tracking** over WebSocket (STOMP), fed by a built-in GPS simulator
- **Redis caching** for vehicles, drivers and last known locations
- **Scheduled jobs**: maintenance alerts, offline vehicle detection, old location cleanup
- **Real-time notifications** through Redis Pub/Sub and WebSocket
- **PDF reports** for the fleet, vehicle maintenance and drivers

## Tech stack

Java 21 · Spring Boot 4 · PostgreSQL 17 · Flyway · Redis 7 · Spring Security · Spring WebSocket · MapStruct · springdoc-openapi · OpenPDF · Docker Compose

## Getting started

**Requirements:** JDK 21 and Docker.

1. Clone the repository:

   ```bash
   git clone https://github.com/Zamir003/fleettrack.git
   cd fleettrack
   ```

2. Create the `.env` file:

   ```bash
   cp .env.example .env
   ```

   Set your own `POSTGRES_PASSWORD`, `ADMIN_PASSWORD` (at least 8 characters) and `JWT_SECRET`. Generate the secret with:

   ```bash
   openssl rand -base64 48
   ```

3. Start PostgreSQL and Redis:

   ```bash
   docker compose up -d
   ```

4. Run the application (on Windows use `mvnw.cmd`):

   ```bash
   ./mvnw spring-boot:run
   ```

Flyway creates the database schema on startup. If there is no admin yet, one is created from `ADMIN_EMAIL` and `ADMIN_PASSWORD`.

| URL | Description |
|---|---|
| http://localhost:8080/swagger-ui.html | API documentation |
| http://localhost:8080/ws-test.html | Live locations and notifications test page |

## Configuration

| Variable | Default | Description |
|---|---|---|
| `POSTGRES_HOST`, `POSTGRES_PORT` | `localhost`, `5433` | Database address |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | required | Database name and credentials |
| `REDIS_HOST`, `REDIS_PORT` | `localhost`, `6379` | Redis address |
| `JWT_SECRET` | required | Base64 key used to sign tokens |
| `JWT_EXPIRATION_SECONDS` | `3600` | Token lifetime |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | required | Initial admin account |
| `ADMIN_FULL_NAME` | `System Administrator` | Initial admin name |
| `SIMULATOR_ENABLED` | `false` | Turns the GPS simulator on or off (`true` in `.env.example`) |
| `MAINTENANCE_CHECK_CRON` | `0 0 8 * * *` | When maintenance is checked |
| `VEHICLE_OFFLINE_THRESHOLD` | `10m` | Time without a signal before a vehicle is offline |
| `LOCATION_CLEANUP_CRON` | `0 0 3 * * *` | When old locations are deleted |
| `LOCATION_RETENTION` | `30d` | How long locations are kept |

Cron times use the `Asia/Baku` time zone.

## API

Log in to get a token:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@fleettrack.local", "password": "<your password>"}'
```

Send it with every other request:

```bash
curl "http://localhost:8080/api/v1/vehicles?status=AVAILABLE&modelYearFrom=2020&sort=make,asc&page=0&size=20" \
  -H "Authorization: Bearer <token>"
```

All paths start with `/api/v1`. Deleting records and managing users is limited to `ADMIN`.

| Resource | Endpoints |
|---|---|
| Auth | `POST /auth/login` |
| Users | `POST, GET /users` · `GET /users/{id}` · `GET /users/me` |
| Drivers | `POST, GET /drivers` · `GET, PUT, DELETE /drivers/{id}` · `PATCH /drivers/{id}/status` · `GET /drivers/{id}/vehicles` |
| Vehicles | `POST, GET /vehicles` · `GET, PUT, DELETE /vehicles/{id}` · `PATCH /vehicles/{id}/status` · `PUT, DELETE /vehicles/{id}/driver` |
| Maintenance | `POST, GET /vehicles/{vehicleId}/maintenance-records` · `GET, PUT, DELETE .../{id}` · `PATCH .../{id}/start`, `/complete`, `/cancel` |
| Locations | `GET /vehicles/{vehicleId}/locations` · `GET /vehicles/{vehicleId}/locations/latest` |
| Notifications | `GET /notifications` |
| Reports (PDF) | `GET /reports/fleet` · `GET /reports/vehicles/{id}/maintenance` · `GET /reports/drivers` |

Errors are returned as `ProblemDetail` (RFC 7807) JSON. See Swagger UI for all parameters and response formats.

## WebSocket

Connect with a STOMP client to `ws://localhost:8080/ws`. Send the access token in the `Authorization` header of the STOMP `CONNECT` frame, then subscribe to:

| Topic | Message |
|---|---|
| `/topic/fleet/locations` | List with the locations of all moving vehicles |
| `/topic/vehicles/{id}/location` | Location of one vehicle |
| `/topic/notifications` | Maintenance and vehicle offline alerts |

```js
// npm install @stomp/stompjs
import { Client } from '@stomp/stompjs';

const client = new Client({
    brokerURL: 'ws://localhost:8080/ws',
    connectHeaders: { Authorization: `Bearer ${accessToken}` }
});

client.onConnect = () => {
    client.subscribe('/topic/notifications', message => console.log(JSON.parse(message.body)));
};

client.activate();
```

The topics are read-only: messages sent by clients are rejected.

Browsers can connect only from the same origin (`localhost:8080`), because no other origins are allowed in `WebSocketConfig`.

The simulator moves only `IN_USE` vehicles, so assign a driver to a vehicle to see it move.

## How notifications work

```
Scheduler → Redis Pub/Sub → Listener → PostgreSQL  (GET /notifications)
                                     → WebSocket   (/topic/notifications)
```

| Type | Sent when |
|---|---|
| `VEHICLE_OFFLINE` | An `IN_USE` vehicle stops sending its location |
| `MAINTENANCE_OVERDUE` | The date of a scheduled maintenance has passed |
| `MAINTENANCE_DUE` | A scheduled maintenance is at most 7 days away (repeated daily) |

## Known limitations

- The WebSocket token is checked only when connecting. An open connection is not closed when the token expires.
- There are no refresh tokens. Log in again when the token expires.
- There are no automated tests.
- The driver report shows only current vehicle assignments, because assignment history is not stored.
- The application does not start without Redis.
