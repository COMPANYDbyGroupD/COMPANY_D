-- ============================================================
-- Anonymous Student Feedback System (EC2493, Company-D)
-- MySQL 8 schema. Matches the JPA entities in the model package.
-- The application can also create these tables itself
-- (spring.jpa.hibernate.ddl-auto=update); this script documents the
-- design and lets the database be created by hand.
--
-- ANONYMITY: access_codes and responses share NO key, ID or ordering.
-- Both reference only feedback_sessions. Responses store the date only.
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_feedback CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE student_feedback;

-- Application account (replace the password; never commit the real one)
-- CREATE USER 'feedback_app'@'localhost' IDENTIFIED BY 'ChangeMe!';
-- GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON student_feedback.* TO 'feedback_app'@'localhost';

-- Staff users: Administrator, Dean, LecturerInCharge (single-table inheritance)
CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    role          VARCHAR(31)  NOT NULL,              -- discriminator: ADMIN, DEAN, LIC
    username      VARCHAR(60)  NOT NULL,
    password_hash VARCHAR(100) NULL,                  -- salted BCrypt (FR24); NULL = no login
    full_name     VARCHAR(120) NOT NULL,
    email         VARCHAR(120) NOT NULL,
    active        BIT(1)       NOT NULL,
    department    VARCHAR(120) NULL,                  -- LIC only
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB;

CREATE TABLE modules (
    code  VARCHAR(12)  NOT NULL,
    name  VARCHAR(150) NOT NULL,
    level INT          NOT NULL,
    PRIMARY KEY (code)
) ENGINE=InnoDB;

CREATE TABLE semesters (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    name       VARCHAR(30) NOT NULL,
    start_date DATE        NOT NULL,
    end_date   DATE        NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_semesters_name (name)
) ENGINE=InnoDB;

-- Questions: RatingQuestion, MultipleChoiceQuestion, TextQuestion (single-table inheritance)
CREATE TABLE questions (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    question_type VARCHAR(31)  NOT NULL,              -- discriminator: RATING, MULTIPLE_CHOICE, TEXT
    prompt        VARCHAR(300) NOT NULL,
    section       VARCHAR(60)  NOT NULL,
    mandatory     BIT(1)       NOT NULL,
    active        BIT(1)       NOT NULL,
    display_order INT          NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE question_options (
    question_id  BIGINT       NOT NULL,
    option_order INT          NOT NULL,
    option_text  VARCHAR(120) NULL,
    PRIMARY KEY (question_id, option_order),
    CONSTRAINT fk_options_question FOREIGN KEY (question_id) REFERENCES questions (id)
) ENGINE=InnoDB;

-- One feedback window for one module + LIC + semester (FR2, FR10)
CREATE TABLE feedback_sessions (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    module_code  VARCHAR(12) NOT NULL,
    lecturer_id  BIGINT      NOT NULL,
    semester_id  BIGINT      NOT NULL,
    open_date    DATE        NOT NULL,
    close_date   DATE        NOT NULL,
    enrolment    INT         NOT NULL,
    status       VARCHAR(20) NOT NULL,                -- SCHEDULED, CLOSED
    public_token VARCHAR(32) NOT NULL,                -- random value in the student link / QR code
    PRIMARY KEY (id),
    UNIQUE KEY uk_sessions_token (public_token),
    CONSTRAINT fk_sessions_module   FOREIGN KEY (module_code) REFERENCES modules (code),
    CONSTRAINT fk_sessions_lecturer FOREIGN KEY (lecturer_id) REFERENCES users (id),
    CONSTRAINT fk_sessions_semester FOREIGN KEY (semester_id) REFERENCES semesters (id)
) ENGINE=InnoDB;

CREATE TABLE session_questions (
    session_id     BIGINT NOT NULL,
    question_order INT    NOT NULL,
    question_id    BIGINT NOT NULL,
    PRIMARY KEY (session_id, question_order),
    CONSTRAINT fk_sq_session  FOREIGN KEY (session_id)  REFERENCES feedback_sessions (id),
    CONSTRAINT fk_sq_question FOREIGN KEY (question_id) REFERENCES questions (id)
) ENGINE=InnoDB;

-- Single-use codes: hash only, no timestamp, no link to responses
CREATE TABLE access_codes (
    id         VARCHAR(36) NOT NULL,                  -- random UUID
    session_id BIGINT      NOT NULL,
    code_hash  CHAR(64)    NOT NULL,                  -- SHA-256 of the plain code
    used       BIT(1)      NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_access_codes_hash (code_hash),
    CONSTRAINT fk_codes_session FOREIGN KEY (session_id) REFERENCES feedback_sessions (id)
) ENGINE=InnoDB;

-- Anonymous responses: random UUID key, date only
CREATE TABLE responses (
    id             VARCHAR(36) NOT NULL,              -- random UUID, so insertion order is hidden
    session_id     BIGINT      NOT NULL,
    submitted_date DATE        NOT NULL,              -- no time stored (anonymity NFR)
    PRIMARY KEY (id),
    CONSTRAINT fk_responses_session FOREIGN KEY (session_id) REFERENCES feedback_sessions (id)
) ENGINE=InnoDB;

CREATE TABLE answers (
    id              VARCHAR(36)   NOT NULL,
    response_id     VARCHAR(36)   NOT NULL,
    question_id     BIGINT        NOT NULL,
    rating_value    INT           NULL,
    selected_option VARCHAR(120)  NULL,
    text_value      VARCHAR(1000) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_answers_response FOREIGN KEY (response_id) REFERENCES responses (id),
    CONSTRAINT fk_answers_question FOREIGN KEY (question_id) REFERENCES questions (id)
) ENGINE=InnoDB;

-- Reports and approval (FR14-FR18)
CREATE TABLE reports (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    session_id     BIGINT        NOT NULL,
    status         VARCHAR(20)   NOT NULL,            -- DRAFT, PENDING_APPROVAL, APPROVED, REJECTED
    file_path      VARCHAR(400)  NULL,
    response_count INT           NOT NULL,
    overall_score  DOUBLE        NULL,
    generated_date DATE          NOT NULL,
    decided_by     VARCHAR(120)  NULL,
    decision_date  DATE          NULL,
    dean_comment   VARCHAR(1000) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_reports_session FOREIGN KEY (session_id) REFERENCES feedback_sessions (id)
) ENGINE=InnoDB;

-- Email delivery status (FR22)
CREATE TABLE email_deliveries (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    report_id       BIGINT       NOT NULL,
    recipient       VARCHAR(120) NOT NULL,
    status          VARCHAR(20)  NOT NULL,            -- SENT, FAILED, RETRYING
    attempts        INT          NOT NULL,
    last_error      VARCHAR(500) NULL,
    last_attempt_at DATETIME(6)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_deliveries_report FOREIGN KEY (report_id) REFERENCES reports (id)
) ENGINE=InnoDB;

-- Audit log of staff actions and status changes (FR19); never student data
CREATE TABLE audit_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    entity_type VARCHAR(40)  NOT NULL,
    entity_id   VARCHAR(40)  NOT NULL,
    action      VARCHAR(60)  NOT NULL,
    old_value   VARCHAR(40)  NULL,
    new_value   VARCHAR(40)  NULL,
    actor       VARCHAR(60)  NOT NULL,
    details     VARCHAR(500) NULL,
    timestamp   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- Administrator alerts (FR15, FR21)
CREATE TABLE admin_alerts (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    category     VARCHAR(60)  NOT NULL,
    message      VARCHAR(500) NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    acknowledged BIT(1)       NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;
