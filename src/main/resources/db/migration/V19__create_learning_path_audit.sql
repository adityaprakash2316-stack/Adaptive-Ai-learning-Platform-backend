CREATE TABLE learning_path_audit (
    id BIGINT NOT NULL AUTO_INCREMENT,

    learning_path_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,

    analytics_mastery_band VARCHAR(255) NOT NULL,
    gap_severity_band VARCHAR(255) NOT NULL,
    recommendation_priority VARCHAR(255) NOT NULL,
    difficulty_level VARCHAR(255) NOT NULL,

    goal_count INT NOT NULL,
    milestone_count INT NOT NULL,
    step_count INT NOT NULL,

    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    UNIQUE KEY uk_learning_path_audit_learning_path_id (learning_path_id),

    INDEX idx_learning_path_audit_student_id (student_id)
);