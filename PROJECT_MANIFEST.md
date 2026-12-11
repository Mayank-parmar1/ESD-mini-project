# Academic ERP — Placement Add Offer Portal

Student: Mayank Parmar  
Roll Number: MT2026066  
Course: CSE513B — Enterprise Software Development  
Use Case: 8.4 — Placement Add Offer

## Main contents

- `frontend/` — React + Vite application, preview mode and real API client.
- `backend/` — Spring Boot REST API, OAuth2/OIDC authentication, role mapping, validation and exception handling.
- `database/` — MariaDB/MySQL schema, relationships, seed records and deliberate reset script.
- `docs/DATABASE_DESIGN.md` — relational model and integrity rules.
- `docs/API_CONTRACTS.md` — API routes and example payload contracts.
- `docs/academic_erp_er_diagram.png` — ER diagram.
- `docs/oauth_login_flow.png` — Google OIDC flow diagram.
- `docs/FINAL_LOCAL_CHECKLIST.md` — machine- and account-dependent work remaining.
- `docs/DEMONSTRATION_SCRIPT.md` — suggested walkthrough and test scenarios.
- `docs/UC8_4_REQUIREMENT_TRACEABILITY.md` — each assigned requirement mapped to its code and database implementation.
- `PROJECT_STATUS.md` — implementation status and caveats.

## Exact Use Case 8.4 choices

Domains: MTech CSE; iMTech ECE.  
Specialisations: Theory & Systems; Data Science.  
The frontend preview, live lookup labels and SQL seed rows use these same choices.

## Important

The default `frontend/.env.local` enables Preview Mode so that the frontend can start without MySQL or Google OAuth. Preview Mode stores sample offers in browser localStorage. It is not a substitute for running the Spring Boot backend, configuring OAuth, or executing the SQL scripts. Complete the checklist before claiming end-to-end verification.
