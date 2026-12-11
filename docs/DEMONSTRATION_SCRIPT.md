# Use Case 8.4 — Demonstration and viva checklist

This project is intentionally limited to Placement Add Offer. It does not implement student job applications, a separate system-administrator role, or an approval/rejection workflow.

## Roles to demonstrate

- **Outreach employee**: database department `Outreach`; internally authorised as `ROLE_ADMIN`; UI label is `OUTREACH EMPLOYEE`. Can list, create, edit and delete placement offers.
- **Other registered employee**: any registered employee outside `Outreach`; internally authorised as `ROLE_USER`; UI label is `NORMAL USER`. Can view offers only.
- **Unregistered or unverified Google account**: sign-in is rejected.

There is no third system administrator in this use case.

## Recommended live demonstration (4–6 minutes)

1. Sign in with the Google account registered under the Outreach department. Point out the `OUTREACH EMPLOYEE` role badge.
2. Open the offer list and create an offer with an organisation, profile, description and maximum intake.
3. Select both domains (`MTech CSE` and `iMTech ECE`) and both specialisations (`Theory & Systems` and `Data Science`). Show that more than one selection can be made in each group.
4. Turn off the minimum-grade toggle and publish. Point out that the list displays `No minimum`.
5. Edit the same offer and clear both checkbox groups. Save and point out `All domains` and `All specialisations`.
6. Create or edit another offer with a minimum grade such as `7.50` and demonstrate that the grade appears in the offer list.
7. Sign out and sign in using the other registered employee. Show that offers remain visible but create/edit/delete controls are not shown.
8. As a negative security check, attempt a write endpoint as the normal user (for example via an API client): the backend must return `403 Forbidden`.
9. Sign in with an unregistered Google account to demonstrate rejection.

## Important test cases

| ID | Test | Expected result |
|---|---|---|
| UC8.4-T1 | Outreach login | User receives `ROLE_ADMIN`; UI says `OUTREACH EMPLOYEE`. |
| UC8.4-T2 | Other employee login | User receives `ROLE_USER`; UI says `NORMAL USER`. |
| UC8.4-T3 | Unregistered email | OAuth login is rejected. |
| UC8.4-T4 | Two domains selected | Both domains are stored and returned. |
| UC8.4-T5 | No domain selected | No domain-filter rows; interpreted as open to all domains. |
| UC8.4-T6 | Two specialisations selected | Both specialisations are stored and returned. |
| UC8.4-T7 | No specialisation selected | No specialisation-filter rows; interpreted as open to all specialisations. |
| UC8.4-T8 | Minimum grade disabled | `minimum_grade` is `NULL`; UI says `No minimum`. |
| UC8.4-T9 | Invalid intake / grade | Request is rejected with a 4xx JSON validation response. |
| UC8.4-T10 | Duplicate organisation + profile | Request is rejected with `409 Conflict`. |
| UC8.4-T11 | Normal user attempts write | Backend returns `403 Forbidden`. |
| UC8.4-T12 | Delete offer | Offer and its filter rows are deleted. |

## Before the demonstration

- Replace the two seed e-mails in `database/03_seed_data.sql` with Google test accounts you control.
- Run database scripts 01, 02 and 03 in order.
- Configure Google OAuth redirect URI `http://localhost:8080/login/oauth2/code/google`.
- Set `VITE_DEMO_MODE=false` in `frontend/.env.local` and restart Vite.
- Run `mvn test` and `npm run build`.
- Capture actual API responses and screenshots from the integrated application. Preview Mode screenshots are only UI evidence, not integration evidence.
