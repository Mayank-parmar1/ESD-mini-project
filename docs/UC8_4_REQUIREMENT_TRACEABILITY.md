# Use Case 8.4 — requirement-to-implementation traceability

This traceability sheet is deliberately limited to the assigned **Placement Add Offer** use case.

| Requirement in the problem statement | Implementation location | Behaviour / verification |
|---|---|---|
| Outreach department employee can log in | `ErpOidcUserService`, `RoleService`, `employees` + `departments` SQL tables | Google OIDC e-mail must be verified and registered. Department `Outreach` maps to `ROLE_ADMIN`. |
| Other registered employees have read-only access | `RoleService`, `OfferController`, `SecurityConfig`, `ProtectedRoute.jsx` | Non-Outreach employees map to `ROLE_USER`; list/detail reads work, writes are rejected at the backend and hidden in the UI. |
| Organisation is part of the offer | `organisations` table, `LookupController`, `LookupService`, `PlacementRequest`, `OfferFormPage.jsx` | Organisation choices are loaded from the database; the request must contain one valid organisation ID. |
| Domain options are MTech CSE and iMTech ECE | `domains` SQL seed, `LookupService`, frontend preview lookup list | Both options can be selected. Empty list means open to all domains. |
| Specialisation options are Theory & Systems and Data Science | `specialisation` SQL seed, `LookupService`, frontend preview lookup list | Both options can be selected. Empty list means open to all specialisations. |
| Minimum grade is optional | `PlacementRequest.minimumGrade`, `Placement.minimumGrade`, `placement.minimum_grade`, form toggle | Disabled / null means no minimum; when present, grade must be 0–10 with at most two decimal places. |
| Maximum intake is specified | `PlacementRequest.intake`, `Placement.intake`, `placement.intake`, form validation | Required whole number from 1 to 1000. |
| Outreach employee can create offers | `OfferController.create`, `PlacementService.create` | `POST /api/offers`, `ROLE_ADMIN`, success 201. |
| Outreach employee can update/delete offers | `OfferController.update/delete`, `PlacementService` | `PUT` returns 200; `DELETE` returns 204 and related filter rows cascade. |
| Eligible constraints can be multiple or empty | `PlacementService.applyFilters`, `placement_filter`, `CheckList` component | One filter row per selected domain/specialisation; none of a category means no restriction for that category. |
| Data and request failures are handled | `PlacementRequest`, `GlobalExceptionHandler`, `JsonSecurityErrorWriter` | Validation 400, missing resource 404, duplicate/constraint conflict 409, unauthenticated 401, forbidden/CSRF 403. |

## Scope boundary

No student job-application form, application tracking, offer approval queue, or third system-administrator role is included. These features are outside Use Case 8.4 and are intentionally excluded.
