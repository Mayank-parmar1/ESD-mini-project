USE academic_erp;

INSERT INTO departments (name, capacity) VALUES
('Outreach', 20),
('Computer Science', 120),
('Electronics and Communication', 90);

-- Replace these two example addresses with Google accounts that you control.
-- The Outreach employee receives ROLE_ADMIN (offer management); the other employee receives ROLE_USER (read-only).
INSERT INTO employees (email, first_name, last_name, department_id) VALUES
('mayankparmar4998@gmail.com', 'Outreach', 'Employee', (SELECT department_id FROM departments WHERE name = 'Outreach')),
('iammayankparmar@gmail.com', 'Normal', 'Employee', (SELECT department_id FROM departments WHERE name = 'Computer Science'));

INSERT INTO organisations (name, address) VALUES
('Google', 'Bengaluru, India'),
('Microsoft', 'Hyderabad, India'),
('Infosys', 'Bengaluru, India'),
('Tata Consultancy Services', 'India');

INSERT INTO domains (program, batch, capacity, qualification) VALUES
('MTech CSE', 2026, 60, 'MTech'),
('iMTech ECE', 2026, 45, 'Integrated MTech');

INSERT INTO specialisation (code, name, description, year, credits_required) VALUES
('TS', 'Theory & Systems', 'Theory, algorithms and systems specialisation', 1, 0),
('DS', 'Data Science', 'Data science and machine learning specialisation', 1, 0);

INSERT INTO placement (organisation_id, profile, description, intake, minimum_grade)
VALUES ((SELECT id FROM organisations WHERE name = 'Microsoft'), 'Cloud Platform Associate',
        'Sample placement offer. Update or remove this record when testing the portal.', 4, 7.50);

INSERT INTO placement_filter (placement_id, domain_id, specialisation_id)
VALUES ((SELECT id FROM placement WHERE profile = 'Cloud Platform Associate' LIMIT 1),
        (SELECT domain_id FROM domains WHERE program = 'iMTech ECE' AND batch = 2026), NULL);
