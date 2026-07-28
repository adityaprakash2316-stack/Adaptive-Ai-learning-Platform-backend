CREATE TABLE decision_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    decision_id VARCHAR(64) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    chosen_action VARCHAR(64) NOT NULL,
    confidence_score DOUBLE NOT NULL,
    confidence_band VARCHAR(16) NOT NULL,
    summary TEXT,
    generated_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE INDEX idx_decision_history_student ON decision_history (student_id, created_at);

CREATE TABLE decision_audit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    decision_id VARCHAR(64) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    rules_satisfied INT NOT NULL,
    rules_failed INT NOT NULL,
    alternatives_considered INT NOT NULL,
    used_ai_narrative BOOLEAN NOT NULL,
    context_completeness DOUBLE NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE INDEX idx_decision_audit_student ON decision_audit (student_id, created_at);
