# Project status — Use Case 8.4 Placement Add Offer

## Included in this source package

- React placement-offers dashboard, preview login, create form and edit form.
- Two-role access model only: Outreach employee (`ROLE_ADMIN`, displayed as `OUTREACH EMPLOYEE`) and other registered employee (`ROLE_USER`, displayed as `NORMAL USER`). No third System Admin, student applications or approval workflow.
- Google OAuth 2.0 / OpenID Connect source configuration, verified e-mail check and department-based role assignment.
- Offer CRUD REST API, lookups, DTO mapping, validation, role protection, CSRF handling and structured JSON errors.
- MariaDB SQL schema, foreign keys, seed data, reset utility and verification queries.
- Exact domain options: MTech CSE and iMTech ECE.
- Exact specialisation options: Theory & Systems and Data Science.
- Empty domain/specialisation selection = open to all; NULL minimum grade = no minimum grade criteria.
- Frontend visual theme, responsive UI and animations with reduced-motion support.
- Documentation for API contracts, database design, requirement traceability, demonstration and integration setup.
- JUnit / Mockito tests for RoleService and PlacementService business rules.

## Important distinction

`frontend/.env.local` defaults to `VITE_DEMO_MODE=true` so the interface can be inspected before database / OAuth integration. Preview mode stores data in browser `localStorage`; it is not the production authentication or persistence layer. Backend access control is enforced separately by Spring Security and method-level authorization.

## Tasks that must be completed on the student's machine

1. Install MariaDB, Java 17, Maven and Node.js 20+.
2. Replace the two example seed emails with verified Google accounts you control.
3. Run SQL scripts 01, 02 and 03 in order; run 05 to inspect the loaded data.
4. Create a Google OAuth Web Client with redirect URI `http://localhost:8080/login/oauth2/code/google`.
5. Export DB and OAuth environment variables; set `VITE_DEMO_MODE=false` and restart Vite.
6. Run `mvn clean test`, `mvn spring-boot:run`, `npm run build` and both-role API/UI tests.
7. Create and push to a personal GitHub repository; replace the report's repository placeholder.
8. Capture integrated screenshots and actual API responses after successful live testing.

## Packaging-environment verification

The source archive has been assembled from the project tree. The environment available during preparation did not contain Maven or a running MariaDB instance, and npm package installation may be restricted. Therefore, no claim is made here that a full Spring Boot build, live database execution, Google OAuth round-trip or end-to-end production integration has passed. Execute the local checks listed above before treating the application as submission-verified.
