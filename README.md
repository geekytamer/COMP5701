# UISP — University Integrated Services Platform

COMP5701 (Web Services & SOA) term project. A set of independent Spring Boot services
that cooperate through SOAP/REST, a service registry and an API gateway.

## Modules

| Module | Port | Style | Owner | Responsibility |
|---|---|---|---|---|
| `registry-service` | 8761 | Eureka | | Service registration & discovery (UDDI role) |
| `gateway` | 8080 | Spring Cloud Gateway | | Single entry point / integration layer |
| `student-service` | 8081 | REST | | Student profiles, academic status |
| `course-service` | 8082 | REST | | Catalogue, prerequisites, seats |
| `finance-service` | 8083 | REST | | Fees, payments, balances |
| `registration-service` | 8084 | SOAP | Tamer | Registration, add/drop, orchestration of the workflow |
| `notification-service` | 8085 | REST / events | Tamer | Enrollment & payment notifications |

Each service has its own on-disk H2 database under `<module>/data/` (H2 console at `/h2-console`).
Services must never touch another service's database — only its published interface.

## Package layout (per service)

```
om.edu.squ.uisp.<service>
├── controller   REST endpoints (or ws/ for SOAP)
├── service      business logic
├── repository   Spring Data JPA repositories
├── model        JPA entities
├── dto          request/response objects exchanged with other services
├── client       clients for calling other services
└── config       security & other configuration
```

## Requirements

- JDK 17+
- Maven 3.9+ (or the Maven bundled with IntelliJ IDEA)

## Build & run

```bash
mvn clean package            # builds every module
```

Start in this order, each in its own terminal (or run the `*Application` classes from IntelliJ):

1. `registry-service` → dashboard at http://localhost:8761
2. the domain services (student, course, finance, registration, notification)
3. `gateway`

```bash
mvn -pl registry-service spring-boot:run
```

## Useful URLs

- Eureka dashboard: http://localhost:8761
- Registration WSDL: http://localhost:8084/ws/registration.wsdl
- Through the gateway: `http://localhost:8080/api/students/...`, `/api/courses/...`, etc.

## Conventions

- Branch per service (`feature/student-service`, ...), PR into `main`.
- Agree on DTO/event formats in `docs/` before implementing clients.
- Security is currently **permit-all** in every service (`config/SecurityConfig`) so the
  skeleton runs — replace it before submission.
