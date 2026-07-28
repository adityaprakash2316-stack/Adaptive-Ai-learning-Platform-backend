CREATE TABLE interventions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(16) NOT NULL,
    trigger_category VARCHAR(32) NOT NULL,
    description TEXT NOT NULL,
    scheduled_for DATETIME,
    created_at DATETIME NOT NULL,
    completed_at DATETIME
);

CREATE INDEX idx_interventions_student ON interventions (student_id, created_at);
CREATE INDEX idx_interventions_student_category_status ON interventions (student_id, trigger_category, status);

CREATE TABLE student_success_score_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    academic_success DOUBLE NOT NULL,
    learning_progress DOUBLE NOT NULL,
    engagement DOUBLE NOT NULL,
    consistency DOUBLE NOT NULL,
    completion DOUBLE NOT NULL,
    knowledge_growth DOUBLE NOT NULL,
    skill_mastery DOUBLE NOT NULL,
    overall_success_index DOUBLE NOT NULL,
    computed_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE INDEX idx_success_score_history_student ON student_success_score_history (student_id, created_at);

CREATE TABLE achievements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    type VARCHAR(16) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(500) NOT NULL,
    awarded_at DATETIME NOT NULL,
    CONSTRAINT uq_achievement_student_title UNIQUE (student_id, title)
);

CREATE INDEX idx_achievements_student ON achievements (student_id, awarded_at);
