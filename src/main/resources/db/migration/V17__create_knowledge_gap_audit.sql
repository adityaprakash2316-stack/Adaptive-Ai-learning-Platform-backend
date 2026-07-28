CREATE TABLE knowledge_gap_audit (
    id BIGINT NOT NULL AUTO_INCREMENT,
    gap_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,

    interaction_count INT NOT NULL,
    feedback_count INT NOT NULL,
    adaptation_count INT NOT NULL,
    tutor_session_count INT NOT NULL,
    analytics_insight_count INT NOT NULL,
    weak_concept_count INT NOT NULL,
    strong_concept_count INT NOT NULL,
    dependency_finding_count INT NOT NULL,
    reason_count INT NOT NULL,

    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uk_knowledge_gap_audit_gap_id (gap_id),
    INDEX idx_knowledge_gap_audit_student (student_id)
);