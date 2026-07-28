CREATE TABLE institutions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    institution_type VARCHAR(64),
    timezone VARCHAR(64)
);

CREATE TABLE courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    subject VARCHAR(128),
    institution_id BIGINT
);

CREATE INDEX idx_courses_institution ON courses (institution_id);

CREATE TABLE classrooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    course_id BIGINT NOT NULL,
    teacher_name VARCHAR(255)
);

CREATE INDEX idx_classrooms_course ON classrooms (course_id);
CREATE INDEX idx_classrooms_teacher ON classrooms (teacher_name);

CREATE TABLE enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    classroom_id BIGINT NOT NULL,
    enrolled_at DATETIME,
    status VARCHAR(32),
    CONSTRAINT uq_enrollment_student_classroom UNIQUE (student_id, classroom_id)
);

CREATE INDEX idx_enrollments_classroom ON enrollments (classroom_id);
CREATE INDEX idx_enrollments_student ON enrollments (student_id);

CREATE TABLE attendance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    classroom_id BIGINT NOT NULL,
    session_date DATE NOT NULL,
    present BOOLEAN NOT NULL,
    minutes_attended INT
);

CREATE INDEX idx_attendance_classroom ON attendance_records (classroom_id, session_date);
CREATE INDEX idx_attendance_student ON attendance_records (student_id, classroom_id);

CREATE TABLE academic_analytics_snapshot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    snapshot_id VARCHAR(64) NOT NULL UNIQUE,
    scope_type VARCHAR(32) NOT NULL,
    scope_id BIGINT,
    student_count INT NOT NULL,
    average_mastery DOUBLE NOT NULL,
    average_engagement DOUBLE NOT NULL,
    average_accuracy DOUBLE NOT NULL,
    attendance_rate DOUBLE,
    at_risk_count INT NOT NULL,
    generated_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE INDEX idx_academic_snapshot_scope ON academic_analytics_snapshot (scope_type, scope_id, created_at);
