CREATE TABLE difficulty_audit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    difficulty_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,

    interaction_count INT NOT NULL,
    feedback_count INT NOT NULL,
    adaptation_count INT NOT NULL,
    tutor_session_count INT NOT NULL,

    gap_mastery_gap_count INT NOT NULL,
    gap_forgotten_concept_count INT NOT NULL,
    gap_prerequisite_gap_count INT NOT NULL,
    gap_revision_need_count INT NOT NULL,

    adjustment_count INT NOT NULL,

    created_at DATETIME(6) NOT NULL
);