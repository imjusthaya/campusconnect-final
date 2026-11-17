-- ======================================================================
-- CampusConnect sample data (fictional people, MariaDB 10.4, XAMPP + phpMyAdmin)
-- Run this ONCE, right after importing schema.sql. All names and student numbers are made up.
-- HOW TO RUN: phpMyAdmin > click campusconnect_db > Import tab > choose this file > Import.
-- Run it on an EMPTY database. If you get "Duplicate entry", the data is already there;
-- to start again, import schema.sql first (that wipes everything), then this file.
-- It has 12 students and 20 requests: 7 COMPLETED, 5 IN_PROGRESS, 8 PENDING.
-- No PENDING request has priority 5 on purpose, so DbTestRunner can run all of its tests.
-- To demo "Process Next", add one priority-5 request in the app first.
-- ======================================================================
SET NAMES utf8mb4;
USE campusconnect_db;

INSERT INTO students (student_id, full_name) VALUES
('202610101', 'Maria Cristina Dela Cruz'),
('202610102', 'Juan Carlos Reyes'),
('202610103', 'Angelica Mae Santos'),
('202610104', 'John Michael Bautista'),
('202610105', 'Jasmine Joy Villanueva'),
('202610106', 'Mark Joseph Ramos'),
('202610107', 'Bianca Nicole Mendoza'),
('202610108', 'Niño Gabriel Peña'),
('202610109', 'Princess Mae Garcia'),
('202610110', 'Rafael Antonio Navarro'),
('202610111', 'Kristine Anne Aquino'),
('202610112', 'Paolo Emmanuel Castillo');

INSERT INTO service_requests (request_id, student_id, category, priority, description, status, created_at) VALUES
(1, '202610101', 'DOCUMENT', 2, 'Request for Transcript of Records (TOR) for a scholarship application.', 'COMPLETED', '2026-10-26 09:10:00'),
(2, '202610102', 'PAYMENT', 3, 'Downpayment of PHP 5,000 was paid at the cashier but is not yet posted in the account.', 'COMPLETED', '2026-10-27 13:40:00'),
(3, '202610103', 'ENROLLMENT', 2, 'Request to change section because the class schedule conflicts with NSTP.', 'COMPLETED', '2026-10-28 10:25:00'),
(4, '202610104', 'ADVISING', 4, 'Advising for shifting from BSIT to BSCS next semester.', 'COMPLETED', '2026-10-29 15:00:00'),
(5, '202610105', 'DOCUMENT', 1, 'Request for Certificate of Enrollment for a PhilHealth requirement.', 'COMPLETED', '2026-10-30 08:55:00'),
(6, '202610106', 'ENROLLMENT', 3, 'Late enrollment request because of a family emergency in the province.', 'COMPLETED', '2026-11-02 11:30:00'),
(7, '202610107', 'PAYMENT', 2, 'Request for a tuition installment plan for the second semester.', 'COMPLETED', '2026-11-03 14:15:00'),
(8, '202610108', 'DOCUMENT', 3, 'Request for Good Moral Certificate for an internship application.', 'IN_PROGRESS', '2026-11-05 09:45:00'),
(9, '202610109', 'ADVISING', 5, 'Urgent advising: failed a prerequisite subject and the enrollment deadline is this week.', 'IN_PROGRESS', '2026-11-06 10:05:00'),
(10, '202610110', 'PAYMENT', 4, 'Official receipt number was not recorded after the online payment through GCash.', 'IN_PROGRESS', '2026-11-09 16:20:00'),
(11, '202610111', 'ENROLLMENT', 3, 'Request to add one elective subject after the adding period.', 'IN_PROGRESS', '2026-11-10 13:00:00'),
(12, '202610112', 'DOCUMENT', 4, 'Correction of name spelling in the student record (Ma. Cristina written as Maria Christina).', 'IN_PROGRESS', '2026-11-11 09:30:00'),
(13, '202610101', 'ADVISING', 2, 'Advice on choosing a thesis adviser and topic for next year.', 'PENDING', '2026-11-12 10:10:00'),
(14, '202610103', 'PAYMENT', 3, 'Request to confirm that the scholarship discount is applied to the tuition balance.', 'PENDING', '2026-11-12 14:50:00'),
(15, '202610104', 'DOCUMENT', 1, 'Request for a copy of the Certificate of Registration (COR).', 'PENDING', '2026-11-13 08:40:00'),
(16, '202610106', 'ENROLLMENT', 2, 'Cross-enrollment request to take one subject in another campus.', 'PENDING', '2026-11-13 11:20:00'),
(17, '202610107', 'ADVISING', 4, 'Need advising about a failed subject and how it affects the graduation timeline.', 'PENDING', '2026-11-14 09:05:00'),
(18, '202610108', 'PAYMENT', 1, 'Question about the miscellaneous fee breakdown in the statement of account.', 'PENDING', '2026-11-14 15:35:00'),
(19, '202610110', 'DOCUMENT', 2, 'Request for Certificate of Grades for an online job application.', 'PENDING', '2026-11-15 10:00:00'),
(20, '202610112', 'ENROLLMENT', 3, 'Request to drop one subject and move to a lighter load.', 'PENDING', '2026-11-16 13:25:00');
