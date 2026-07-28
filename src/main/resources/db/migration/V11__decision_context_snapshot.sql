CREATE TABLE decision_context_snapshot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    snapshot_id VARCHAR(255) NOT NULL UNIQUE,
    context_id VARCHAR(255) NOT NULL,

    student_id BIGINT,
    session_id BIGINT,

    prediction_summary LONGTEXT,
    prediction_explanation_summary LONGTEXT,
    learning_profile_summary LONGTEXT,
    memory_summary LONGTEXT,
    knowledge_graph_summary LONGTEXT,
    behavior_summary LONGTEXT,
    feature_summary_json LONGTEXT,

    context_version VARCHAR(255),

    created_at DATETIME(6) NOT NULL
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;