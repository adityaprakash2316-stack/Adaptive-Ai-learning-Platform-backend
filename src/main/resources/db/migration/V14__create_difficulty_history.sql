CREATE TABLE difficulty_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    difficulty_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,

    recommended_difficulty VARCHAR(255) NOT NULL,

    challenge_score_value DOUBLE NOT NULL,
    challenge_score_band VARCHAR(255) NOT NULL,

    confidence_value DOUBLE NOT NULL,
    confidence_band VARCHAR(255) NOT NULL,

    explanation LONGTEXT,
    supporting_factors_summary LONGTEXT,
    highlights_summary LONGTEXT,

    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL
);