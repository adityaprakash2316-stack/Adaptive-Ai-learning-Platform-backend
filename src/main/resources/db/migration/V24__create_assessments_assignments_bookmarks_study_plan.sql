-- Backs the student-facing Assessments, Assignments, Bookmarks and Study
-- Planner pages, which previously had no matching backend resource at all
-- (the frontend was pointed at literal /UNMAPPED/* placeholder paths).

CREATE TABLE assessments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    subject VARCHAR(120) NOT NULL,
    question_count INT NOT NULL,
    duration_minutes INT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'not-started',
    score_percent INT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE INDEX idx_assessments_student ON assessments (student_id, created_at);

CREATE TABLE assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    subject VARCHAR(120) NOT NULL,
    due_date DATETIME NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'pending',
    grade VARCHAR(16),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE INDEX idx_assignments_student ON assignments (student_id, due_date);

CREATE TABLE bookmarks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    type VARCHAR(16) NOT NULL,
    href VARCHAR(500) NOT NULL,
    saved_at DATETIME NOT NULL
);

CREATE INDEX idx_bookmarks_student ON bookmarks (student_id, saved_at);

CREATE TABLE study_plan_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    subject VARCHAR(120) NOT NULL,
    day VARCHAR(3) NOT NULL,
    start_time VARCHAR(5) NOT NULL,
    end_time VARCHAR(5) NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL
);

CREATE INDEX idx_study_plan_items_student ON study_plan_items (student_id, day);