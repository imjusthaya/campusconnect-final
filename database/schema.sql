-- ======================================================================
-- CampusConnect database schema (MariaDB 10.4, XAMPP + phpMyAdmin)
-- Table and column names come from Amitie's campusconnect_db.sql.
-- Revised version: adds ENGINE/charset on every table (the original mixed utf8mb4 and the
-- server default, which can break the foreign key), the CHECK rules,
-- CREATE DATABASE IF NOT EXISTS, and DROP TABLE IF EXISTS (child table first).
--
-- HOW TO RUN: phpMyAdmin > Import tab (no database needs to be selected) > choose this file > Import.
-- WARNING: running this again DELETES all CampusConnect data and rebuilds empty tables.
-- ======================================================================

CREATE DATABASE IF NOT EXISTS campusconnect_db
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campusconnect_db;

-- Child table first, because it points to students.
DROP TABLE IF EXISTS service_requests;
DROP TABLE IF EXISTS students;

CREATE TABLE students (
  student_id VARCHAR(20)  NOT NULL,
  full_name  VARCHAR(100) NOT NULL,
  PRIMARY KEY (student_id),
  CONSTRAINT chk_students_name CHECK (CHAR_LENGTH(TRIM(full_name)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE service_requests (
  request_id  BIGINT        NOT NULL AUTO_INCREMENT,
  student_id  VARCHAR(20)   NOT NULL,
  category    VARCHAR(12)   NOT NULL,
  priority    INT           NOT NULL,
  description VARCHAR(500)  NOT NULL,
  status      VARCHAR(12)   NOT NULL DEFAULT 'PENDING',
  created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (request_id),
  KEY fk_requests_student (student_id),
  CONSTRAINT fk_requests_student FOREIGN KEY (student_id) REFERENCES students (student_id),
  CONSTRAINT chk_requests_category CHECK (category IN ('ENROLLMENT', 'DOCUMENT', 'PAYMENT', 'ADVISING')),
  CONSTRAINT chk_requests_priority CHECK (priority BETWEEN 1 AND 5),
  CONSTRAINT chk_requests_status   CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED')),
  CONSTRAINT chk_requests_text     CHECK (CHAR_LENGTH(TRIM(description)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
