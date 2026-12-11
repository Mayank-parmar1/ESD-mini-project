USE academic_erp;

-- Quick verification queries after scripts 01, 02 and 03 have completed.
SELECT department_id, name, capacity FROM departments ORDER BY department_id;
SELECT employee_id, email, first_name, last_name, department_id FROM employees ORDER BY employee_id;
SELECT id, name, address FROM organisations ORDER BY id;
SELECT domain_id, program, batch, capacity, qualification FROM domains ORDER BY domain_id;
SELECT specialisation_id, code, name FROM specialisation ORDER BY specialisation_id;

SELECT p.id, o.name AS organisation, p.profile, p.intake, p.minimum_grade,
       COUNT(DISTINCT pf.domain_id) AS selected_domain_count,
       COUNT(DISTINCT pf.specialisation_id) AS selected_specialisation_count
FROM placement p
JOIN organisations o ON o.id = p.organisation_id
LEFT JOIN placement_filter pf ON pf.placement_id = p.id
GROUP BY p.id, o.name, p.profile, p.intake, p.minimum_grade
ORDER BY p.id;
