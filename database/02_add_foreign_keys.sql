USE academic_erp;
ALTER TABLE employees
  ADD CONSTRAINT fk_employee_department FOREIGN KEY (department_id)
  REFERENCES departments(department_id) ON UPDATE CASCADE ON DELETE RESTRICT;
ALTER TABLE placement
  ADD CONSTRAINT fk_placement_organisation FOREIGN KEY (organisation_id)
  REFERENCES organisations(id) ON UPDATE CASCADE ON DELETE RESTRICT;
ALTER TABLE placement_filter
  ADD CONSTRAINT fk_filter_placement FOREIGN KEY (placement_id)
  REFERENCES placement(id) ON UPDATE CASCADE ON DELETE CASCADE,
  ADD CONSTRAINT fk_filter_domain FOREIGN KEY (domain_id)
  REFERENCES domains(domain_id) ON UPDATE CASCADE ON DELETE RESTRICT,
  ADD CONSTRAINT fk_filter_specialisation FOREIGN KEY (specialisation_id)
  REFERENCES specialisation(specialisation_id) ON UPDATE CASCADE ON DELETE RESTRICT;
