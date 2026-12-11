# Database design report — Academic ERP Placement Add Offer

Database: `academic_erp` (MariaDB / MySQL-compatible). The schema supports the two Use Case 8.4 portal roles by associating each registered employee with a department; an employee in `Outreach` is the offer manager, while other registered employees are read-only users.

## Tables

| Table | Primary key | Relevant columns and constraints |
|---|---|---|
| `departments` | `department_id` | `name` is unique; `capacity > 0`. |
| `employees` | `employee_id` | `email` is unique; `department_id` references `departments`. |
| `organisations` | `id` | `name` is unique; address is optional. |
| `domains` | `domain_id` | Unique `(program, batch)`; positive capacity. The seed choices are MTech CSE and iMTech ECE. |
| `specialisation` | `specialisation_id` | Unique code. The seed choices are Theory & Systems and Data Science. |
| `placement` | `id` | References an organisation; intake 1–1000; minimum grade nullable or 0–10; unique organisation/profile. |
| `placement_filter` | `id` | References one placement and either one domain or one specialisation. XOR check prevents both/neither in the same row. |

## Relationship summary

- `departments` 1 → N `employees`.
- `organisations` 1 → N `placement`.
- `placement` 1 → N `placement_filter`.
- `domains` 1 → N `placement_filter` (for rows where `domain_id` is present).
- `specialisation` 1 → N `placement_filter` (for rows where `specialisation_id` is present).

## Representation of optional/multiple constraints

The form posts arrays named `domainIds` and `specialisationIds`. The service removes duplicate IDs, verifies every selected ID exists, and creates one `placement_filter` row for each selected item. No domain filter rows means open to all domains; no specialisation filter rows means open to all specialisations. `minimum_grade = NULL` indicates no grade requirement. Maximum intake is a required positive integer.

## SQL deployment order

1. `database/01_create_tables.sql`
2. `database/02_add_foreign_keys.sql`
3. `database/03_seed_data.sql`

`database/04_drop_tables.sql` deletes the schema's tables and data and is only for deliberate resets.

The SQL scripts are included in the project. They must be run against the user's MariaDB/MySQL instance to verify the live database. This source bundle does not contain a claim that the local database has already been executed.
