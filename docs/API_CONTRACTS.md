# REST API contracts — Placement Add Offer

All endpoints are served by the Spring Boot application on port `8080`. The project has only two roles for Use Case 8.4: the Outreach employee is internally `ROLE_ADMIN` (shown in the UI as `OUTREACH EMPLOYEE`), while other registered employees are `ROLE_USER` (shown as `NORMAL USER`). Requests and responses use JSON except the `204 No Content` delete/logout responses. Authenticated API calls use the session cookie; write requests include the `X-XSRF-TOKEN` header read from the `XSRF-TOKEN` cookie.

| Method | Endpoint | Purpose | Authorization | Success |
|---|---|---|---|---|
| GET | `/api/offers` | List offers | ADMIN / USER | 200 |
| GET | `/api/offers/{id}` | Read one offer | ADMIN / USER | 200 |
| POST | `/api/offers` | Create offer | ADMIN | 201 + Location |
| PUT | `/api/offers/{id}` | Replace offer fields and filters | ADMIN | 200 |
| DELETE | `/api/offers/{id}` | Delete offer and cascade filters | ADMIN | 204 |
| GET | `/api/organisations` | Organisation choices | ADMIN / USER | 200 |
| GET | `/api/domains` | Domain choices | ADMIN / USER | 200 |
| GET | `/api/specialisations` | Specialisation choices | ADMIN / USER | 200 |
| GET | `/api/auth/me` | Current user/role and CSRF cookie | ADMIN / USER | 200 |
| POST | `/api/auth/logout` | End current session | ADMIN / USER | 204 |

## Create/update request DTO

```json
{
  "organisationId": 1,
  "profile": "Software Engineer",
  "description": "Backend and distributed systems",
  "intake": 5,
  "minimumGrade": 8.0,
  "domainIds": [1, 2],
  "specialisationIds": [1, 2]
}
```

`minimumGrade` may be `null`; both ID arrays may be empty. In the real API, an empty array means no restriction for that filter category. Organisation ID, profile and intake are required.

## Error DTO shape

```json
{
  "timestamp": "2026-12-11T05:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/offers",
  "fieldErrors": {"profile": "Profile is required"}
}
```

The examples illustrate the DTO contract. Capture actual HTTP responses after configuring and running the local backend and database.
