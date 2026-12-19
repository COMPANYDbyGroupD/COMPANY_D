-- ============================================================
-- Company-D Student Feedback System: database tables
-- Branch: feature/d1-persistence (Edirisinghe)
-- Works on MySQL 8 and on H2 (demo mode). Database.createTables() runs this file
-- every time the program starts. IF NOT EXISTS means old data is kept.
--
-- ANONYMITY: access_codes and responses have no shared column.
-- Both only point to feedback_sessions. Responses keep the DATE only.
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role VARCHAR(10) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    active BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS modules (
    code VARCHAR(10) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    module_level INT NOT NULL
);

CREATE TABLE IF NOT EXISTS semesters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL
);

-- options: multiple choice options joined with | for example Always|Mostly|Sometimes
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_type VARCHAR(20) NOT NULL,
    prompt VARCHAR(500) NOT NULL,
    section VARCHAR(100) NOT NULL,
    mandatory BOOLEAN NOT NULL,
    display_order INT NOT NULL,
    active BOOLEAN NOT NULL,
    options VARCHAR(1000)
);

-- question_ids: the question ids in order, joined with commas, for example 1001,1002,1003
CREATE TABLE IF NOT EXISTS feedback_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    public_token VARCHAR(32) NOT NULL UNIQUE,
    module_code VARCHAR(10) NOT NULL,
    lecturer_id BIGINT NOT NULL,
    semester_id BIGINT NOT NULL,
    open_date DATE NOT NULL,
    close_date DATE NOT NULL,
    enrolment INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    question_ids VARCHAR(2000) NOT NULL,
    FOREIGN KEY (module_code) REFERENCES modules(code),
    FOREIGN KEY (lecturer_id) REFERENCES users(id),
    FOREIGN KEY (semester_id) REFERENCES semesters(id)
);

-- Only the SHA-256 hash of each code. No time column on purpose.
CREATE TABLE IF NOT EXISTS access_codes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    code_hash VARCHAR(64) NOT NULL,
    used BOOLEAN NOT NULL,
    UNIQUE (session_id, code_hash),
    FOREIGN KEY (session_id) REFERENCES feedback_sessions(id)
);

-- Random UUID id and date only. No student, code, IP address or time.
CREATE TABLE IF NOT EXISTS responses (
    id VARCHAR(36) PRIMARY KEY,
    session_id BIGINT NOT NULL,
    submitted_date DATE NOT NULL,
    FOREIGN KEY (session_id) REFERENCES feedback_sessions(id)
);

CREATE TABLE IF NOT EXISTS answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    response_id VARCHAR(36) NOT NULL,
    question_id BIGINT NOT NULL,
    rating_value INT,
    selected_option VARCHAR(200),
    text_value VARCHAR(1000),
    FOREIGN KEY (response_id) REFERENCES responses(id),
    FOREIGN KEY (question_id) REFERENCES questions(id)
);

CREATE TABLE IF NOT EXISTS reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    response_count INT NOT NULL,
    overall_score DOUBLE NOT NULL,
    pdf_path VARCHAR(300),
    html_path VARCHAR(300),
    created_at DATETIME NOT NULL,
    decided_by VARCHAR(100),
    decision_date DATETIME,
    dean_comment VARCHAR(1000),
    FOREIGN KEY (session_id) REFERENCES feedback_sessions(id)
);

CREATE TABLE IF NOT EXISTS email_deliveries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    recipient VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    attempts INT NOT NULL,
    last_attempt_at DATETIME,
    last_error VARCHAR(500),
    FOREIGN KEY (report_id) REFERENCES reports(id)
);

CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    actor VARCHAR(100) NOT NULL,
    entity_type VARCHAR(30) NOT NULL,
    entity_id VARCHAR(40),
    action VARCHAR(40) NOT NULL,
    old_value VARCHAR(40),
    new_value VARCHAR(40),
    details VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS admin_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(40) NOT NULL,
    message VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL,
    acknowledged BOOLEAN NOT NULL
);
