CREATE TABLE insight_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    insight_id VARCHAR(64) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    headline TEXT,
    mastery_score DOUBLE NOT NULL,
    engagement_score DOUBLE NOT NULL,
    accuracy_score DOUBLE NOT NULL,
    weak_topic_count INT NOT NULL,
    strong_topic_count INT NOT NULL,
    actionable_insight_count INT NOT NULL,
    weak_topics_summary TEXT,
    generated_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE INDEX idx_insight_history_student ON insight_history (student_id, created_at);

CREATE TABLE insight_audit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    insight_id VARCHAR(64) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    concept_mastery_rows_read INT NOT NULL,
    analytics_snapshots_read INT NOT NULL,
    goals_read INT NOT NULL,
    used_ai_narrative BOOLEAN NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE INDEX idx_insight_audit_student ON insight_audit (student_id, created_at);
