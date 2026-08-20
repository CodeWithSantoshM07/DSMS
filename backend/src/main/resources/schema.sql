-- ============================================================
-- DSMS - Database Schema (MySQL 8)
-- Reference schema that matches the JPA entity mappings. In normal
-- operation Hibernate auto-creates/updates the tables from the entities
-- (spring.jpa.hibernate.ddl-auto=update), so this file is kept as
-- documentation of the designed schema for the viva / manual setup.
-- ============================================================

CREATE DATABASE IF NOT EXISTS dsms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dsms;

-- ------------------------------------------------------------
-- Admins
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admins (
    admin_id   BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(255) NOT NULL,
    PRIMARY KEY (admin_id),
    UNIQUE KEY uk_admins_email (email)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Students
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT        NOT NULL AUTO_INCREMENT,
    name       VARCHAR(255)  NOT NULL,
    email      VARCHAR(255)  NOT NULL,
    password   VARCHAR(255)  NOT NULL,
    department VARCHAR(255)  NOT NULL,
    cgpa       DECIMAL(4,2)  NOT NULL,
    income     DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (student_id),
    UNIQUE KEY uk_students_email (email)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Scholarships - BASE table for JOINED inheritance strategy.
-- Subtype-specific columns live in merit_scholarships / need_based_scholarships.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS scholarships (
    scholarship_id      BIGINT        NOT NULL AUTO_INCREMENT,
    scholarship_type    VARCHAR(31)   NOT NULL,       -- discriminator: MERIT / NEED_BASED
    name                VARCHAR(255)  NOT NULL,
    description         VARCHAR(1000) NOT NULL,
    base_amount         DECIMAL(12,2) NOT NULL,
    min_cgpa            DECIMAL(4,2)  NOT NULL,
    max_income          DECIMAL(12,2) NOT NULL,
    managed_by_admin_id BIGINT        NULL,
    PRIMARY KEY (scholarship_id),
    CONSTRAINT fk_scholarship_admin FOREIGN KEY (managed_by_admin_id) REFERENCES admins (admin_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Merit Scholarship - subclass of Scholarship (JOINED inheritance)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS merit_scholarships (
    scholarship_id       BIGINT        NOT NULL,
    bonus_per_cgpa_point DECIMAL(19,2) NULL,
    PRIMARY KEY (scholarship_id),
    CONSTRAINT fk_merit_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships (scholarship_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Need-Based Scholarship - subclass of Scholarship (JOINED inheritance)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS need_based_scholarships (
    scholarship_id         BIGINT        NOT NULL,
    max_need_bonus_percent DECIMAL(19,2) NULL,
    PRIMARY KEY (scholarship_id),
    CONSTRAINT fk_need_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships (scholarship_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Applications - join entity linking Student <-> Scholarship
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS applications (
    application_id    BIGINT        NOT NULL AUTO_INCREMENT,
    student_id        BIGINT        NOT NULL,
    scholarship_id    BIGINT        NOT NULL,
    is_eligible       BIT(1)        NOT NULL,
    calculated_amount DECIMAL(12,2) NULL,
    status            VARCHAR(30)   NOT NULL,
    applied_at        DATETIME(6)   NOT NULL,
    decided_at        DATETIME(6)   NULL,
    remark            VARCHAR(500)  NULL,
    PRIMARY KEY (application_id),
    CONSTRAINT fk_app_student     FOREIGN KEY (student_id)     REFERENCES students (student_id),
    CONSTRAINT fk_app_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships (scholarship_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Verifications - one-to-one with Applications
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS verifications (
    verification_id       BIGINT       NOT NULL AUTO_INCREMENT,
    application_id        BIGINT       NOT NULL,
    status                VARCHAR(20)  NOT NULL,
    remark                VARCHAR(500) NULL,
    validated_by_admin_id BIGINT       NULL,
    verified_at           DATETIME(6)  NULL,
    PRIMARY KEY (verification_id),
    UNIQUE KEY uk_verification_application (application_id),
    CONSTRAINT fk_verification_application FOREIGN KEY (application_id)        REFERENCES applications (application_id),
    CONSTRAINT fk_verification_admin       FOREIGN KEY (validated_by_admin_id) REFERENCES admins (admin_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Verification documents - collection table for file references
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS verification_documents (
    verification_id BIGINT       NOT NULL,
    document_path   VARCHAR(255) NULL,
    CONSTRAINT fk_verif_doc FOREIGN KEY (verification_id) REFERENCES verifications (verification_id)
) ENGINE=InnoDB;
