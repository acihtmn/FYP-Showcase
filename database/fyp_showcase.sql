-- FYP-Showcase database (MySQL / XAMPP)
-- REFERENCE for Sabrina. Run in phpMyAdmin > SQL tab, or MySQL Workbench.

CREATE DATABASE IF NOT EXISTS fyp_showcase;
USE fyp_showcase;

-- drop in reverse order of foreign keys, so the script can be run again
DROP TABLE IF EXISTS PROJECT_VIEW;
DROP TABLE IF EXISTS EVALUATION;
DROP TABLE IF EXISTS FYP_PROJECT;
DROP TABLE IF EXISTS EVALUATION_WEIGHT;
DROP TABLE IF EXISTS TECHNOLOGY_DOMAIN;
DROP TABLE IF EXISTS USERS;

-- 1. USERS (students and lecturers)
CREATE TABLE USERS (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,          -- PBKDF2 hash, never plain text
    role        VARCHAR(10)  NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_role CHECK (role IN ('STUDENT', 'LECTURER'))
);

-- 2. TECHNOLOGY_DOMAIN
CREATE TABLE TECHNOLOGY_DOMAIN (
    domain_id   INT AUTO_INCREMENT PRIMARY KEY,
    domain_name VARCHAR(50) NOT NULL UNIQUE
);

-- 3. FYP_PROJECT
CREATE TABLE FYP_PROJECT (
    project_id       INT AUTO_INCREMENT PRIMARY KEY,
    student_id       INT          NOT NULL,
    domain_id        INT          NOT NULL,
    project_title    VARCHAR(200) NOT NULL,
    project_year     INT          NOT NULL,
    supervisor_name  VARCHAR(100) NOT NULL,
    description      TEXT         NOT NULL,
    demo_link        VARCHAR(255),
    status           VARCHAR(10)  NOT NULL DEFAULT 'DRAFT',
    submission_date  DATE,
    published_date   DATE,
    CONSTRAINT fk_project_student FOREIGN KEY (student_id) REFERENCES USERS(user_id),
    CONSTRAINT fk_project_domain  FOREIGN KEY (domain_id)  REFERENCES TECHNOLOGY_DOMAIN(domain_id),
    CONSTRAINT chk_status CHECK (status IN ('DRAFT', 'SUBMITTED', 'EVALUATED', 'PUBLISHED', 'HIDDEN'))
);

-- 4. EVALUATION (one evaluation per project)
CREATE TABLE EVALUATION (
    evaluation_id      INT AUTO_INCREMENT PRIMARY KEY,
    project_id         INT          NOT NULL UNIQUE,
    lecturer_id        INT          NOT NULL,
    prototype_score    DECIMAL(5,2) NOT NULL,
    report_score       DECIMAL(5,2) NOT NULL,
    presentation_score DECIMAL(5,2) NOT NULL,
    final_score        DECIMAL(5,2) NOT NULL,
    evaluation_date    DATE         NOT NULL,
    CONSTRAINT fk_eval_project  FOREIGN KEY (project_id)  REFERENCES FYP_PROJECT(project_id) ON DELETE CASCADE,
    CONSTRAINT fk_eval_lecturer FOREIGN KEY (lecturer_id) REFERENCES USERS(user_id)
);

-- 5. PROJECT_VIEW (engagement log for the dashboard)
CREATE TABLE PROJECT_VIEW (
    view_id       INT AUTO_INCREMENT PRIMARY KEY,
    project_id    INT         NOT NULL,
    viewer_type   VARCHAR(10) NOT NULL,
    view_datetime DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_view_project FOREIGN KEY (project_id) REFERENCES FYP_PROJECT(project_id) ON DELETE CASCADE,
    CONSTRAINT chk_viewer CHECK (viewer_type IN ('GUEST', 'STUDENT', 'LECTURER'))
);

-- 6. EVALUATION_WEIGHT (configurable weights, must add up to 100)
CREATE TABLE EVALUATION_WEIGHT (
    criterion          VARCHAR(20) PRIMARY KEY,
    weight_percentage  INT NOT NULL,
    CONSTRAINT chk_weight CHECK (weight_percentage BETWEEN 0 AND 100)
);

-- ---------- sample data ----------

INSERT INTO TECHNOLOGY_DOMAIN (domain_name) VALUES
('Artificial Intelligence'),
('Web Development'),
('Mobile Application'),
('Internet of Things'),
('Cybersecurity'),
('Data Science'),
('AR / VR'),
('Game Development');

INSERT INTO EVALUATION_WEIGHT (criterion, weight_percentage) VALUES
('Prototype', 40),
('Report', 30),
('Presentation', 30);

-- sample lecturer for testing
-- email: lecturer@uitm.edu.my   password: Lecturer123
INSERT INTO USERS (full_name, email, password, role) VALUES
('Dr Sample Lecturer', 'lecturer@uitm.edu.my',
 '65536:gBq/rZcrMyxdgKEMSEZy5w==:jebjhzpkIgXUGQzSuy4xjySCc3YOu9I2i/jZ4D0vu58=', 'LECTURER');
