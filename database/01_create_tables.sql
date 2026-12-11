CREATE DATABASE IF NOT EXISTS academic_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE academic_erp;

CREATE TABLE departments (
    department_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    PRIMARY KEY (department_id),
    CONSTRAINT uq_departments_name UNIQUE (name),
    CONSTRAINT chk_departments_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

CREATE TABLE employees (
    employee_id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(190) NOT NULL,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NULL,
    department_id BIGINT NOT NULL,
    PRIMARY KEY (employee_id),
    CONSTRAINT uq_employees_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE organisations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(160) NOT NULL,
    address VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_organisations_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE domains (
    domain_id BIGINT NOT NULL AUTO_INCREMENT,
    program VARCHAR(100) NOT NULL,
    batch INT NOT NULL,
    capacity INT NOT NULL,
    qualification VARCHAR(120) NULL,
    PRIMARY KEY (domain_id),
    CONSTRAINT uq_domains_program_batch UNIQUE (program, batch),
    CONSTRAINT chk_domains_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

CREATE TABLE specialisation (
    specialisation_id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500) NULL,
    year INT NULL,
    credits_required INT NULL,
    PRIMARY KEY (specialisation_id),
    CONSTRAINT uq_specialisation_code UNIQUE (code)
) ENGINE=InnoDB;

CREATE TABLE placement (
    id BIGINT NOT NULL AUTO_INCREMENT,
    organisation_id BIGINT NOT NULL,
    profile VARCHAR(160) NOT NULL,
    description VARCHAR(2000) NULL,
    intake INT NOT NULL,
    minimum_grade DECIMAL(4,2) NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_placement_intake CHECK (intake BETWEEN 1 AND 1000),
    CONSTRAINT chk_placement_grade CHECK (minimum_grade IS NULL OR minimum_grade BETWEEN 0 AND 10),
    CONSTRAINT uq_placement_org_profile UNIQUE (organisation_id, profile)
) ENGINE=InnoDB;

CREATE TABLE placement_filter (
    id BIGINT NOT NULL AUTO_INCREMENT,
    placement_id BIGINT NOT NULL,
    domain_id BIGINT NULL,
    specialisation_id BIGINT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_placement_filter_xor CHECK (
      (domain_id IS NOT NULL AND specialisation_id IS NULL) OR
      (domain_id IS NULL AND specialisation_id IS NOT NULL)
    ),
    CONSTRAINT uq_placement_domain UNIQUE (placement_id, domain_id),
    CONSTRAINT uq_placement_specialisation UNIQUE (placement_id, specialisation_id)
) ENGINE=InnoDB;
