CREATE TABLE knowledge_gap_history (
    id BIGINT NOT NULL AUTO_INCREMENT,

    gap_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,

    severity_value DOUBLE NOT NULL,
    severity_band VARCHAR(255) NOT NULL,

    confidence_value DOUBLE NOT NULL,
    confidence_band VARCHAR(255) NOT NULL,

    missing_concept_count INT NOT NULL,
    weak_concept_count INT NOT NULL,
    prerequisite_gap_count INT NOT NULL,
    mastery_gap_count INT NOT NULL,
    forgotten_concept_count INT NOT NULL,
    revision_need_count INT NOT NULL,

    headline LONGTEXT,
    highlights_summary LONGTEXT,
    revision_areas_summary LONGTEXT,

    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uk_knowledge_gap_history_gap_id (gap_id),
    INDEX idx_knowledge_gap_history_student (student_id)
);