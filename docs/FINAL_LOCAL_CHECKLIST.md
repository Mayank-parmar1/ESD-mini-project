# Local integration checklist for Mayank Parmar (MT2026066)

This is the list of tasks that depend on the developer's own machine, Google account and database.

## 1. Database
- [ ] Install MariaDB/MySQL (XAMPP is optional; the backend uses the MariaDB JDBC driver).
- [ ] Start the database service.
- [ ] Replace the two placeholder employee emails in `database/03_seed_data.sql` with Google email addresses you control.
- [ ] Execute `01_create_tables.sql`, `02_add_foreign_keys.sql`, and `03_seed_data.sql` in that order; then run `05_verify_data.sql` to inspect the seed rows.
- [ ] Verify tables and seed rows in `academic_erp`.

## 2. Google OAuth
- [ ] Create a Google Cloud project and configure OAuth consent / test users.
- [ ] Create a Web application OAuth client.
- [ ] Set the authorised redirect URI to `http://localhost:8080/login/oauth2/code/google`.
- [ ] Keep the client ID and client secret private; set them as environment variables only.
- [ ] Verify the Outreach employee receives internal `ROLE_ADMIN` (UI: `OUTREACH EMPLOYEE`) and the other registered employee receives `ROLE_USER` (UI: `NORMAL USER`).

## 3. Run and verify
- [ ] Set `VITE_DEMO_MODE=false` in `frontend/.env.local` (or remove the file) and restart Vite.
- [ ] Start Spring Boot using `mvn spring-boot:run` from `backend/`.
- [ ] Start React using `npm run dev` from `frontend/`.
- [ ] Test list, create, read, update, delete, duplicate rejection and invalid form submissions.
- [ ] Test that a Normal User cannot POST, PUT or DELETE, including a direct API request.
- [ ] Test an unregistered Google account is rejected.
- [ ] Capture actual HTTP responses and screenshots; do not describe preview-mode localStorage as database persistence.

## 4. Submission / GitHub
- [ ] Create your own GitHub repository.
- [ ] Push the project without committing `.env.local`, OAuth secrets or database passwords.
- [ ] Replace the GitHub placeholder in your report with your real repository URL.
- [ ] Run `mvn test` and `npm run build` locally and record the real results.
