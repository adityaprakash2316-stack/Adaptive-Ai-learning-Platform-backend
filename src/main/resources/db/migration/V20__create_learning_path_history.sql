CREATE TABLE learning_path_history (
    id BIGINT NOT NULL AUTO_INCREMENT,

    learning_path_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,

    primary_goal_type VARCHAR(255) NOT NULL,

    goal_count INT NOT NULL,
    milestone_count INT NOT NULL,

    priority_order_summary LONGTEXT,
    expected_completion_timeline DATE NOT NULL,

    headline LONGTEXT,
    highlights_summary LONGTEXT,

    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    UNIQUE KEY uk_learning_path_history_learning_path_id (learning_path_id),

    INDEX idx_learning_path_history_student_id (student_id)
);