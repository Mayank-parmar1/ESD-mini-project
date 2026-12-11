# Academic ERP — Placement Add Offer Portal

**Student:** Mayank Parmar  
**Roll number:** MT2026066  
**Course:** CSE513B — Enterprise Software Development  
**Assigned use case:** 8.4 — Placement Add Offer

This is a full-stack implementation of the assigned Placement Add Offer workflow. It intentionally stays within Use Case 8.4: it does not add student job applications, a third system-administrator role, or offer approval/rejection workflows.

## 1. Scope and roles

| Person using the portal | Database rule | Internal Spring Security role | Portal access |
|---|---|---|---|
| Outreach employee | Employee's department is `Outreach` | `ROLE_ADMIN` | View, create, edit and delete placement offers |
| Other registered employee | Employee belongs to another department | `ROLE_USER` | View placement offers only |
| Unregistered or unverified Google account | No matching registered employee / unverified address | No role | Sign-in rejected |

For clarity, the UI displays `OUTREACH EMPLOYEE` instead of the internal `ADMIN` label. There is no separate global system-admin role in this use case.

## 2. Exact eligibility options from Use Case 8.4

- **Domains:** `MTech CSE`, `iMTech ECE`.
- **Specialisations:** `Theory & Systems`, `Data Science`.
- Multiple options may be selected in either group.
- Leaving the domain group empty means the offer is open to all domains.
- Leaving the specialisation group empty means the offer is open to all specialisations.
- Minimum grade is optional. `NULL` means there is no minimum grade requirement.
- Maximum intake is required and must be a whole number from 1 to 1000.
- Organisation and profile are required. The same organisation cannot list the same profile twice (case-insensitive).

## 3. Features and modules

### React frontend

- Google sign-in entry point and local preview entry points for Outreach Employee / Normal User.
- Searchable placement-offer table with organisation, profile, eligibility, minimum grade and intake.
- Create and edit forms with dropdowns, checkbox multi-select, Select all / Clear, optional minimum-grade toggle and client-side validation.
- Delete confirmation and role-aware action visibility.
- High-contrast navy / teal / coral design, button feedback animations, keyboard focus styles and reduced-motion support.
- Preview Mode stores records in browser `localStorage` to allow the interface to be reviewed before the backend is configured.

### Spring Boot backend

- REST controllers for offers, lookup lists and current-user/logout operations.
- DTO-based API boundary; JPA entities are not returned directly.
- Transactional service layer with organisation / eligibility validation and duplicate-profile checks.
- Google OpenID Connect login with employee lookup and department-based role mapping.
- Verified Google e-mail check, CSRF protection and JSON responses for API authentication / authorization failures.
- Global exception handling with appropriate 4xx / 5xx JSON error responses.

### MariaDB database

- Normalised relational schema with departments, employees, organisations, domains, specialisation, placement and placement_filter tables.
- Primary keys, unique constraints, check constraints and foreign-key referential actions.
- `placement_filter` uses one row per selected domain or specialisation; an XOR check ensures exactly one of those references is populated per row.

## 4. Technology stack

| Layer | Technology |
|---|---|
| Frontend | React 18.3.1, React Router 6.28.0, Vite 5.4.10, CSS |
| Backend | Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA |
| Validation | Jakarta Bean Validation |
| Authentication / security | Spring Security, OAuth2 Client, Google OpenID Connect, CSRF |
| Database | MariaDB / MySQL-compatible SQL; MariaDB JDBC driver |
| Testing | JUnit 5, Mockito, Spring Boot Test, Spring Security Test, H2 dependency |
| Build tools | Maven, npm, Git |

## 5. Project structure

```text
Academic-ERP-Placement-Add-Offer/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/academic/erp/
│       │   ├── config/        # Spring Security configuration
│       │   ├── controller/    # Offer, lookup and auth REST controllers
│       │   ├── dto/           # Request / response DTOs and API error
│       │   ├── entity/        # JPA entity mappings
│       │   ├── exception/     # Domain exceptions and global handler
│       │   ├── repository/    # Spring Data JPA repositories
│       │   ├── security/      # Google OIDC service, role mapping, JSON security errors
│       │   └── service/       # Business rules, lookup service and mapper
│       ├── main/resources/application.yml
│       └── test/              # JUnit / Mockito tests
├── database/
│   ├── 01_create_tables.sql
│   ├── 02_add_foreign_keys.sql
│   ├── 03_seed_data.sql
│   ├── 04_drop_tables.sql
│   └── 05_verify_data.sql
├── docs/
│   ├── API_CONTRACTS.md
│   ├── DATABASE_DESIGN.md
│   ├── DEMONSTRATION_SCRIPT.md
│   ├── FINAL_LOCAL_CHECKLIST.md
│   ├── academic_erp_er_diagram.png
│   └── oauth_login_flow.png
└── frontend/
    ├── package.json
    ├── .env.example
    └── src/
        ├── components/
        ├── context/
        ├── pages/
        ├── services/api.js
        └── styles.css
```

## 6. Quick start — frontend preview

The archive includes `frontend/.env.local` with `VITE_DEMO_MODE=true`. This mode does not need the database or backend.

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173/login`. Use the two preview choices to inspect the Outreach Employee and Normal User interfaces. Preview Mode uses sample users and browser-local data; it does **not** prove Google OAuth, database persistence or backend-enforced authorisation.

## 7. Full local integration — Ubuntu / Linux

### 7.1 Install prerequisites

Install Java 17, Maven and MariaDB using your Linux package manager. Install Node.js 20 or later and npm (use NodeSource or nvm if the distribution package is older than Node 20).

```bash
sudo apt update
sudo apt install openjdk-17-jdk maven mariadb-server
java -version
mvn -version
node -v
npm -v
```

Start MariaDB:

```bash
sudo systemctl enable --now mariadb
sudo systemctl status mariadb
```

### 7.2 Configure a local database user

Open the MariaDB shell:

```bash
sudo mariadb
```

Create a dedicated application account (choose your own strong local password):

```sql
CREATE USER 'erp_app'@'localhost' IDENTIFIED BY 'CHANGE_THIS_LOCAL_PASSWORD';
GRANT ALL PRIVILEGES ON academic_erp.* TO 'erp_app'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

If the `academic_erp` schema does not exist yet, the database-level grant can still be created on standard MariaDB installations; otherwise run script 01 first and then grant access.

### 7.3 Update seed e-mails

Before running the seed script, open `database/03_seed_data.sql` and replace:

- `outreach.employee@example.com` with the Google e-mail address to use for the Outreach role.
- `normal.employee@example.com` with the Google e-mail address to use for the read-only Normal User role.

Both e-mail addresses must be accounts you control and that have verified Google e-mail addresses.

### 7.4 Execute database scripts in order

From the project root:

```bash
sudo mariadb < database/01_create_tables.sql
sudo mariadb academic_erp < database/02_add_foreign_keys.sql
sudo mariadb academic_erp < database/03_seed_data.sql
sudo mariadb academic_erp < database/05_verify_data.sql
```

Do **not** run `04_drop_tables.sql` during normal setup. It deletes the project tables and their data; use it only when intentionally resetting the database.

If using a MariaDB account other than root to run scripts, grant it the required create/alter/insert privileges. Use the dedicated `erp_app` account only for application runtime access.

### 7.5 Configure Google OAuth

1. Create or select a project in Google Cloud Console.
2. Configure the OAuth consent screen and add both test Google accounts to the test-user list if the app is in Testing mode.
3. Create an OAuth Client ID of type **Web application**.
4. Add this exact authorised redirect URI:

   `http://localhost:8080/login/oauth2/code/google`

5. Save the client ID and secret privately. Do not commit them to Git.

### 7.6 Set backend environment variables

Open a terminal in the project root and export these values (replace the OAuth client values and local database password):

```bash
export DB_URL='jdbc:mariadb://localhost:3306/academic_erp'
export DB_USERNAME='erp_app'
export DB_PASSWORD='CHANGE_THIS_LOCAL_PASSWORD'
export GOOGLE_CLIENT_ID='YOUR_GOOGLE_CLIENT_ID'
export GOOGLE_CLIENT_SECRET='YOUR_GOOGLE_CLIENT_SECRET'
export FRONTEND_URL='http://localhost:5173'
export ADMIN_DEPARTMENT='Outreach'
```

Spring Boot does not load `.env.example` automatically. Export variables in the same terminal before starting the backend.

### 7.7 Switch off preview and run the backend

Open `frontend/.env.local` and set:

```text
VITE_DEMO_MODE=false
```

Restart the Vite server after changing this setting. In a terminal at the project root:

```bash
cd backend
mvn clean test
mvn spring-boot:run
```

The backend listens at `http://localhost:8080`.

### 7.8 Run the frontend

Open a second terminal at the project root:

```bash
cd frontend
npm install
npm run build
npm run dev
```

Open `http://localhost:5173/login`. The Vite proxy forwards `/api`, `/oauth2` and the OAuth callback initiation path to the backend.

## 8. REST API contracts

All `/api/**` routes require an authenticated session. The offer mutation methods additionally require `ROLE_ADMIN` (Outreach employee). Write requests must include the `X-XSRF-TOKEN` header matching the `XSRF-TOKEN` cookie.

| Method | Endpoint | Purpose | Access | Success |
|---|---|---|---|---|
| GET | `/api/offers` | List all offers | Both roles | 200 |
| GET | `/api/offers/{id}` | Get one offer | Both roles | 200 |
| POST | `/api/offers` | Create an offer | Outreach employee | 201 + Location |
| PUT | `/api/offers/{id}` | Update an offer | Outreach employee | 200 |
| DELETE | `/api/offers/{id}` | Delete an offer | Outreach employee | 204 |
| GET | `/api/organisations` | Organisation lookup | Both roles | 200 |
| GET | `/api/domains` | Domain lookup | Both roles | 200 |
| GET | `/api/specialisations` | Specialisation lookup | Both roles | 200 |
| GET | `/api/auth/me` | Current account, role and CSRF token | Both roles | 200 |
| POST | `/api/auth/logout` | End session | Both roles | 204 |

Example create request:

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

For no eligibility restriction, pass empty arrays and `minimumGrade: null`:

```json
{
  "organisationId": 1,
  "profile": "Software Engineer - Open",
  "description": "Open to all programmes and specialisations.",
  "intake": 3,
  "minimumGrade": null,
  "domainIds": [],
  "specialisationIds": []
}
```

The central API client is `frontend/src/services/api.js`; React pages call service functions rather than issuing their own `fetch` calls. It centralises cookies, CSRF headers, response parsing and error propagation. The backend uses request/response DTOs to avoid exposing JPA entities.

## 9. Database design summary

| Table | Purpose | Key rules |
|---|---|---|
| departments | Organisation departments | Unique department name; positive capacity |
| employees | Registered employees | Unique e-mail; FK to department |
| organisations | Hiring organisations | Unique organisation name |
| domains | Academic programmes | Unique `(program, batch)`; positive capacity |
| specialisation | Academic specialisations | Unique code |
| placement | Placement offer | FK to organisation; unique organisation/profile; intake 1–1000; grade nullable or 0–10 |
| placement_filter | Multi-value eligibility filters | Each row references exactly one domain OR one specialisation; cascade on offer deletion |

`placement_filter` holds one row per selected domain or specialisation. No rows of a category mean open to all in that category. `minimum_grade = NULL` means no grade restriction. More detailed relationships are in `docs/DATABASE_DESIGN.md` and `docs/academic_erp_er_diagram.png`.

## 10. Validation and exception handling

- Required organisation, profile and maximum intake are validated.
- Profile length is limited to 160 characters; description to 2,000 characters.
- Intake must be a whole number from 1 to 1,000.
- Optional minimum grade must be between 0 and 10 with at most two decimal places.
- Missing organisation or offer maps to 404; invalid eligibility IDs / malformed requests to 400; duplicate offer or database integrity conflict to 409.
- Unauthenticated API calls receive JSON 401; forbidden role or invalid/missing CSRF token receives JSON 403.
- Unexpected failures return a generic JSON 500 without leaking internal details.

## 11. Testing and presentation

Backend unit tests include role mapping and placement-service rules: Outreach vs other department, unregistered accounts, empty eligibility constraints, multiple domain/specialisation selection, duplicate IDs, unknown IDs, duplicate organisation/profile, update replacement of filters and missing-offer deletion.

See `docs/DEMONSTRATION_SCRIPT.md` for a concise walkthrough and expected test cases. Run these on your machine before submission:

```bash
cd backend && mvn test
cd ../frontend && npm run build
```

Then demonstrate both roles using registered Google accounts. In particular, show one offer with both domains and both specialisations selected, another with no selected filters and no minimum grade, and the Normal User read-only view.

## 12. GitHub repository

Create a new empty repository under your own GitHub account. From the project root:

```bash
git init
git add .
git commit -m "Implement Academic ERP Placement Add Offer use case"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```

Replace the placeholder remote with your repository URL. The project `.gitignore` excludes `.env`, `frontend/.env.local`, `node_modules`, build output and Maven `target` folders. Never commit OAuth secrets or database passwords.

## 13. Remaining machine-specific work

This source bundle is prepared for local integration, but credentials and local services must be configured on the machine used for demonstration. Install MariaDB and Java/Maven, run the SQL scripts, register two verified Google accounts, create the Google OAuth client, set environment variables, turn Preview Mode off, run all tests/builds, and capture final live screenshots / HTTP responses after integration. Do not represent Preview Mode as proof of backend authentication or database persistence.
# ESD-mini-project
# ESD-mini-project
