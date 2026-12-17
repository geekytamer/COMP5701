# UISP Integration Contracts

This is the agreement between services. **Registration Service calls these endpoints exactly as
written here** — if you change a path or field name, update this file and tell the integrator.

All REST bodies are JSON (`Content-Type: application/json`). Field names are camelCase.
Services find each other through Eureka by `spring.application.name`, so those names are
part of the contract too.

| Service | `spring.application.name` | Port |
|---|---|---|
| Student | `student-service` | 8081 |
| Course | `course-service` | 8082 |
| Finance | `finance-service` | 8083 |
| Registration | `registration-service` | 8084 |
| Notification | `notification-service` | 8085 |

Errors: return `404` when the resource doesn't exist, `409` for a business conflict
(e.g. no seats left), `400` for bad input. Body (optional): `{"error": "...", "message": "..."}`.

---

## 1. Student Service (needed by Registration)

### `GET /api/students/{studentId}`

`200 OK`
```json
{
  "studentId": 1,
  "fullName": "Ahmed Al-Busaidi",
  "email": "s123456@student.squ.edu.om",
  "academicStatus": "ACTIVE",
  "completedCourses": ["COMP2101", "COMP3401"]
}
```

- `studentId`: a unique, automatically generated numeric ID (`Long`. The ID is assigned when a student is created and must be used consistently across all services.
- `academicStatus`: one of `ACTIVE`, `PROBATION`, `SUSPENDED`, `GRADUATED`, `WITHDRAWN`. Registration allows `ACTIVE` and `PROBATION` only.
- `completedCourses`: course codes the student has passed (used for the prerequisite check).
- `404` if the student doesn't exist.

### Authentication and authorization

Student Service uses HTTP Basic authentication.

- `USER` (Registration Service): read-only access (`GET`).
- `ADMIN`: full access (`GET`, `POST`, `PUT`, `DELETE`).
- `401` for missing or invalid credentials.
- `403` for insufficient permissions.

---

---

## 2. Course Service (needed by Registration)

### `GET /api/courses/{courseCode}`

`200 OK`
```json
{
  "courseCode": "COMP5701",
  "title": "Web Services & SOA",
  "credits": 3,
  "capacity": 30,
  "availableSeats": 4,
  "offered": true,
  "prerequisites": ["COMP3401"]
}
```
`404` if the course doesn't exist.

### `POST /api/courses/{courseCode}/seats/reserve`
Takes one seat (decrements `availableSeats`). Must be atomic.
- `200 OK` → same body as `GET` (with the updated seat count)
- `409 Conflict` → no seats left

### `POST /api/courses/{courseCode}/seats/release`
Gives one seat back (used on drop, and to undo a reservation when a later step fails).
- `200 OK` → same body as `GET`

---

## 3. Finance Service (needed by Registration)

### `GET /api/finance/students/{studentId}/status`

`200 OK`
```json
{
  "studentId": "S123456",
  "outstandingBalance": 0.0,
  "financialHold": false
}
```
Registration is rejected if `financialHold` is `true` or `outstandingBalance > 0`.
A student with no finance record should return `200` with balance `0` and no hold.

### Payment events (Finance → Notification)
When a payment is recorded, Finance should send a `PAYMENT_RECEIVED` event to Notification
(section 5).

---

## 4. Registration Service (SOAP — owned by Tamer)

WSDL: `http://localhost:8084/ws/registration.wsdl`
Namespace: `http://uisp.squ.edu.om/registration`

| Operation | Request | Response |
|---|---|---|
| Register for a course | `RegisterCourseRequest` (`studentId`, `courseCode`, `semester`) | `RegisterCourseResponse` (`success`, `enrollmentId`, `status`, `message`, `failureReason`) |
| Drop a course | `DropCourseRequest` (`studentId`, `courseCode`, `semester`) | `DropCourseResponse` (`success`, `message`) |
| List enrollments | `GetStudentEnrollmentsRequest` (`studentId`, optional `semester`) | `GetStudentEnrollmentsResponse` (list of `enrollment`) |

`failureReason` values: `STUDENT_NOT_FOUND`, `STUDENT_NOT_ELIGIBLE`, `COURSE_NOT_FOUND`,
`COURSE_NOT_OFFERED`, `PREREQUISITES_NOT_MET`, `NO_SEATS_AVAILABLE`, `FINANCIAL_HOLD`,
`ALREADY_ENROLLED`, `NOT_ENROLLED`, `SERVICE_UNAVAILABLE`.

### Registration workflow (Requirement 5)

```
Client ──SOAP──> Registration
  1. Student  GET  /api/students/{id}            → exists? ACTIVE/PROBATION?
  2. Course   GET  /api/courses/{code}           → exists? offered? prerequisites met?
  3. Finance  GET  /api/finance/students/{id}/status → no hold, no balance?
  4. Registration: not already enrolled?
  5. Course   POST /api/courses/{code}/seats/reserve  → seat taken (409 → reject)
  6. Registration: save enrollment
       └─ if saving fails → Course POST .../seats/release  (compensation)
  7. Notification POST /api/notifications/events (REGISTRATION_CONFIRMED / _REJECTED)
       └─ best effort: a notification failure never undoes a registration
```

---

## 5. Notification Service (owned by Tamer)

### `POST /api/notifications/events`  — any service can publish an event

```json
{
  "eventType": "REGISTRATION_CONFIRMED",
  "sourceService": "registration-service",
  "studentId": "S123456",
  "recipientEmail": "s123456@student.squ.edu.om",
  "details": {
    "courseCode": "COMP5701",
    "semester": "FALL2026",
    "enrollmentId": "42"
  }
}
```
- `eventType`: `REGISTRATION_CONFIRMED`, `REGISTRATION_REJECTED`, `COURSE_DROPPED`,
  `PAYMENT_RECEIVED`, `BALANCE_DUE`.
- `details`: free-form string map; keys used per event type:
  - registration events: `courseCode`, `semester`, `enrollmentId`, `reason`
  - payment events: `amount`, `reference`, `outstandingBalance`
- `recipientEmail` optional (Notification stores it if given).
- `202 Accepted` → the stored notification.

### `GET /api/notifications?studentId=S123456`
List a student's notifications, newest first.

### `GET /api/notifications/{id}`
One notification. `404` if not found.
