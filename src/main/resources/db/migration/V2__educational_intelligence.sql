-- EducationalIntelligenceHistory.java
CREATE TABLE educational_intelligence_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    profile_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    educational_score_value DOUBLE NOT NULL,
    educational_score_band VARCHAR(255) NOT NULL,
    learning_readiness VARCHAR(255) NOT NULL,
    analytics_id VARCHAR(255) NOT NULL,
    personalization_id VARCHAR(255) NOT NULL,
    knowledge_gap_id VARCHAR(255) NOT NULL,
    recommendation_id VARCHAR(255) NOT NULL,
    difficulty_id VARCHAR(255) NOT NULL,
    learning_path_id VARCHAR(255) NOT NULL,
    reflection_id VARCHAR(255) NOT NULL,
    confidence_completeness_ratio DOUBLE NOT NULL,
    headline LONGTEXT,
    highlights_summary LONGTEXT,
    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_educational_intelligence_history_student_id ON educational_intelligence_history (student_id);
