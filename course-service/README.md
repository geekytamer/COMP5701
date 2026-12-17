# UISP Course Service

A Spring Boot REST microservice for the COMP5701 University Integrated Services Platform.
It provides course catalogue management, prerequisite eligibility checks, and concurrency-safe
seat reservation/release. The module is designed to be a child of the repository's root Maven
project; it is not a standalone Maven application.

## Integration settings

- Maven artifact: `course-service`
- Java: 17 (inherited from the root project)
- Spring Boot: 3.5.6 (inherited from the root project)
- Service name: `course-service`
- Port: `8082`
- Eureka: `http://localhost:8761/eureka/`
- Database: persistent H2 file database

## REST endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/courses` | List courses; optional `?department=CS` filter |
| GET | `/api/courses/{courseCode}` | Retrieve the Registration Service course contract |
| POST | `/api/courses` | Create a course (201) |
| PUT | `/api/courses/{courseCode}` | Update course details |
| DELETE | `/api/courses/{courseCode}` | Delete a course (204) |
| POST | `/api/courses/{courseCode}/check-eligibility` | Check offering, seats, and prerequisites |
| POST | `/api/courses/{courseCode}/seats/reserve` | Atomically reserve one seat |
| POST | `/api/courses/{courseCode}/seats/release` | Atomically release one occupied seat |

The original ZIP's shorter seat paths (`/{courseCode}/reserve` and `/{courseCode}/release`)
remain as compatibility aliases. The `/seats/...` paths are the official COMP5701 contract.

## Registration Service response

`GET /api/courses/{courseCode}` returns the contract fields:

```json
{
  "courseCode": "COMP5701",
  "title": "Web Services & SOA",
  "department": "CS",
  "credits": 3,
  "capacity": 30,
  "availableSeats": 1,
  "offered": true,
  "prerequisites": ["COMP2101", "COMP3501"]
}
```

`department` is retained from the original Course Service for course-management functionality.
The Registration Service's DTO ignores unknown fields. The required contract properties retain
their exact field names and types.

## Seat safety

Seat reservations and releases use conditional database `UPDATE` queries. Reservation increments
`enrolledCount` only while the course is offered and `enrolledCount < maxCapacity`. The update is
performed as one database operation, preventing two concurrent requests from reserving the same
final seat. Release decrements only when `enrolledCount > 0`.

## Security compatibility

The existing COMP5701 Registration Service Feign client does not attach HTTP Basic credentials to
Course Service requests. This module therefore preserves the current repository scaffold's
permit-all policy rather than introducing credentials that would break registration integration.

## Build and test

Run these commands from the COMP5701 repository root:

```bash
mvn -pl course-service -am clean verify
```

The test profile uses an isolated in-memory H2 database and disables Eureka client registration.
