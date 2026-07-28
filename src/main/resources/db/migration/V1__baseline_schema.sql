-- Baseline schema for the tutor-backend project, generated from the JPA
-- entity definitions in com.smart.tutor.model as of Chapter 11G.
--
-- This is the schema Hibernate ddl-auto:update has been creating locally up
-- to this point. From here on, Flyway is the single source of truth for
-- schema changes; ddl-auto is set to validate in every profile so drift
-- between entities and migrations is caught at startup instead of silently
-- patched by Hibernate.

-- Auto-generated baseline schema (review before use)

-- AdaptationAudit.java
CREATE TABLE adaptation_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    adaptation_count INT NOT NULL,
    average_session_performance DOUBLE NOT NULL,
    reinforced_concept_count INT NOT NULL,
    flagged_concept_count INT NOT NULL,
    final_adaptation_state VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- AdaptationHistory.java
CREATE TABLE adaptation_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    adaptation_id VARCHAR(255) NOT NULL UNIQUE,
    tutor_session_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    adaptation_state VARCHAR(255) NOT NULL,
    overall_session_performance DOUBLE NOT NULL,
    strengths_summary LONGTEXT,
    improvement_areas_summary LONGTEXT,
    motivation_score_after DOUBLE,
    persistence_score_after DOUBLE,
    behavior_id BIGINT,
    feature_store_id BIGINT,
    adaptation_headline LONGTEXT,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- AnalyticsAudit.java
CREATE TABLE analytics_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    analytics_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    tutor_session_count INT NOT NULL,
    interaction_count INT NOT NULL,
    feedback_count INT NOT NULL,
    adaptation_count INT NOT NULL,
    diagnosis_count INT NOT NULL,
    behavior_count INT NOT NULL,
    insight_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- AnalyticsHistory.java
CREATE TABLE analytics_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    analytics_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    headline LONGTEXT,
    highlights_summary LONGTEXT,
    learning_velocity_value DOUBLE NOT NULL,
    learning_velocity_band VARCHAR(255) NOT NULL,
    mastery_score DOUBLE NOT NULL,
    mastery_band VARCHAR(255) NOT NULL,
    engagement_score DOUBLE NOT NULL,
    engagement_band VARCHAR(255) NOT NULL,
    accuracy_score DOUBLE NOT NULL,
    accuracy_band VARCHAR(255) NOT NULL,
    insight_count INT NOT NULL,
    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Concept.java
CREATE TABLE concepts (
    id BIGINT AUTO_INCREMENT NOT NULL,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(2000),
    difficulty VARCHAR(255) NOT NULL,
    common_misconception VARCHAR(2000),
    subject VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ConceptPrerequisite.java
CREATE TABLE concept_prerequisites (
    id BIGINT AUTO_INCREMENT NOT NULL,
    concept_id BIGINT NOT NULL,
    prerequisite_id BIGINT NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ConversationAudit.java
CREATE TABLE conversation_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    conversation_id VARCHAR(255) NOT NULL UNIQUE,
    tutor_session_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    turn_count INT NOT NULL,
    final_phase VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ConversationHistory.java
CREATE TABLE conversation_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    conversation_id VARCHAR(255) NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    turn_number INT NOT NULL,
    message_type VARCHAR(255) NOT NULL,
    message LONGTEXT NOT NULL,
    conversation_state VARCHAR(255) NOT NULL,
    current_tutor_step INT NOT NULL,
    expected_student_action VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ConversationTemplate.java
CREATE TABLE conversation_template (
    id BIGINT AUTO_INCREMENT NOT NULL,
    message_type VARCHAR(255) NOT NULL,
    template_key VARCHAR(255) NOT NULL,
    template_text LONGTEXT NOT NULL,
    active BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- DecisionContextAuditRecord.java
CREATE TABLE decision_context_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    context_id VARCHAR(255) NOT NULL,
    student_id BIGINT,
    session_id BIGINT,
    context_created_at DATETIME(6),
    valid BIT(1) NOT NULL,
    finding_count INT NOT NULL,
    critical_finding_count INT NOT NULL,
    policy_satisfied_count INT NOT NULL,
    policy_violation_count INT NOT NULL,
    rule_satisfied_count INT NOT NULL,
    rule_failed_count INT NOT NULL,
    missing_prediction BIT(1) NOT NULL,
    missing_explanation BIT(1) NOT NULL,
    missing_learning_profile BIT(1) NOT NULL,
    missing_memory BIT(1) NOT NULL,
    missing_knowledge_graph BIT(1) NOT NULL,
    missing_feature_summary BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- DocumentChunk.java
CREATE TABLE document_chunks (
    id BIGINT AUTO_INCREMENT NOT NULL,
    source_name VARCHAR(255) NOT NULL,
    chunk_index INT NOT NULL,
    content VARCHAR(4000) NOT NULL,
    embedding_json VARCHAR(8000) NOT NULL,
    concept_id BIGINT,
    ingested_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ExecutionAudit.java
CREATE TABLE execution_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    execution_plan_id VARCHAR(255) NOT NULL UNIQUE,
    blueprint_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    finding_count INT NOT NULL,
    warning_finding_count INT NOT NULL,
    valid BIT(1) NOT NULL,
    confidence_overall DOUBLE NOT NULL,
    stage_coverage DOUBLE NOT NULL,
    step_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ExecutionHistory.java
CREATE TABLE execution_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    execution_plan_id VARCHAR(255) NOT NULL UNIQUE,
    blueprint_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    step_count INT NOT NULL,
    checkpoint_count INT NOT NULL,
    valid BIT(1) NOT NULL,
    confidence_overall DOUBLE NOT NULL,
    stage_coverage DOUBLE NOT NULL,
    estimated_session_duration_minutes INT NOT NULL,
    headline VARCHAR(1024),
    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ExplainabilityRecord.java
CREATE TABLE explainability_records (
    id BIGINT AUTO_INCREMENT NOT NULL,
    agent_name VARCHAR(255) NOT NULL,
    student_id BIGINT,
    session_id BIGINT,
    concept_id BIGINT,
    decision_summary VARCHAR(500),
    reasoning VARCHAR(2000),
    confidence DOUBLE,
    outcome VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- FeatureStore.java
CREATE TABLE feature_store (
    id BIGINT AUTO_INCREMENT NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    behavior_id BIGINT NOT NULL,
    feature_version VARCHAR(255) NOT NULL,
    feature_vector_json VARCHAR(4000) NOT NULL,
    quality_score DOUBLE NOT NULL,
    feature_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE INDEX idx_feature_store_student ON feature_store (student_id);
CREATE INDEX idx_feature_store_session ON feature_store (session_id);
CREATE INDEX idx_feature_store_behavior ON feature_store (behavior_id);

-- FeedbackAudit.java
CREATE TABLE feedback_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    feedback_count INT NOT NULL,
    average_feedback_confidence DOUBLE NOT NULL,
    achievement_recognition_count INT NOT NULL,
    improvement_flag_count INT NOT NULL,
    final_reflection_state VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- FeedbackHistory.java
CREATE TABLE feedback_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    feedback_id VARCHAR(255) NOT NULL UNIQUE,
    tutor_session_id VARCHAR(255) NOT NULL,
    interaction_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    feedback_type VARCHAR(255) NOT NULL,
    reflection_state VARCHAR(255) NOT NULL,
    feedback_message LONGTEXT,
    motivation_message LONGTEXT,
    strengths_summary LONGTEXT,
    improvement_areas_summary LONGTEXT,
    next_recommendation LONGTEXT,
    session_summary LONGTEXT,
    feedback_confidence_overall DOUBLE NOT NULL,
    current_session_performance DOUBLE NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- InteractionAudit.java
CREATE TABLE interaction_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    interaction_count INT NOT NULL,
    average_interaction_score DOUBLE NOT NULL,
    correct_count INT NOT NULL,
    incorrect_count INT NOT NULL,
    partial_count INT NOT NULL,
    skipped_count INT NOT NULL,
    final_correctness VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- InteractionHistory.java
CREATE TABLE interaction_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    interaction_id VARCHAR(255) NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    interaction_number INT NOT NULL,
    current_execution_step INT NOT NULL,
    lesson_type VARCHAR(255),
    correctness VARCHAR(255) NOT NULL,
    interaction_score DOUBLE NOT NULL,
    accuracy_score DOUBLE NOT NULL,
    confidence_score DOUBLE NOT NULL,
    engagement_score DOUBLE NOT NULL,
    participation_score DOUBLE NOT NULL,
    completion_score DOUBLE NOT NULL,
    attempt_number INT NOT NULL,
    response_time_millis BIGINT NOT NULL,
    summary_headline LONGTEXT,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- LearningDiagnosisAudit.java
CREATE TABLE learning_diagnosis_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    diagnosis_id VARCHAR(255) NOT NULL,
    reasoning_id VARCHAR(255),
    student_id BIGINT,
    session_id BIGINT,
    confidence_overall DOUBLE NOT NULL,
    source_reliability DOUBLE NOT NULL,
    classification_consistency DOUBLE NOT NULL,
    reliable BIT(1) NOT NULL,
    finding_count INT NOT NULL,
    critical_finding_count INT NOT NULL,
    warning_finding_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- LearningDiagnosisHistory.java
CREATE TABLE learning_diagnosis_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    diagnosis_id VARCHAR(255) NOT NULL,
    reasoning_id VARCHAR(255),
    student_id BIGINT,
    session_id BIGINT,
    headline VARCHAR(500),
    learning_style VARCHAR(255) NOT NULL,
    learning_foundation VARCHAR(255) NOT NULL,
    knowledge_readiness VARCHAR(255) NOT NULL,
    retention_status VARCHAR(255) NOT NULL,
    reasoning_ability VARCHAR(255) NOT NULL,
    learning_stability VARCHAR(255) NOT NULL,
    learning_momentum VARCHAR(255) NOT NULL,
    motivation VARCHAR(255) NOT NULL,
    cognitive_load VARCHAR(255) NOT NULL,
    confidence_overall DOUBLE NOT NULL,
    source_reliability DOUBLE NOT NULL,
    classification_consistency DOUBLE NOT NULL,
    diagnosed_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- LessonAudit.java
CREATE TABLE lesson_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    delivery_count INT NOT NULL,
    final_lesson_type VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- LessonHistory.java
CREATE TABLE lesson_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    lesson_id VARCHAR(255) NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    delivery_number INT NOT NULL,
    lesson_type VARCHAR(255) NOT NULL,
    current_execution_step INT NOT NULL,
    objective LONGTEXT NOT NULL,
    expected_outcome LONGTEXT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- LessonTemplate.java
CREATE TABLE lesson_template (
    id BIGINT AUTO_INCREMENT NOT NULL,
    lesson_type VARCHAR(255) NOT NULL,
    template_key VARCHAR(255) NOT NULL,
    explanation_text LONGTEXT NOT NULL,
    practice_instructions_text LONGTEXT NOT NULL,
    difficulty_level VARCHAR(255) NOT NULL,
    estimated_duration_minutes INT NOT NULL,
    active BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- PersonalizationAudit.java
CREATE TABLE personalization_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    profile_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    tutor_session_count INT NOT NULL,
    interaction_count INT NOT NULL,
    feedback_count INT NOT NULL,
    adaptation_count INT NOT NULL,
    behavior_count INT NOT NULL,
    analytics_insight_count INT NOT NULL,
    preference_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- PersonalizationHistory.java
CREATE TABLE personalization_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    profile_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    learning_style VARCHAR(255) NOT NULL,
    preferred_pace VARCHAR(255) NOT NULL,
    preferred_session_duration_minutes INT NOT NULL,
    preferred_difficulty VARCHAR(255) NOT NULL,
    preferred_explanation_style VARCHAR(255) NOT NULL,
    preferred_example_type VARCHAR(255) NOT NULL,
    preferred_revision_frequency VARCHAR(255) NOT NULL,
    preferred_assessment_style VARCHAR(255) NOT NULL,
    preferred_interaction_style VARCHAR(255) NOT NULL,
    motivation_pattern VARCHAR(255) NOT NULL,
    confidence_value DOUBLE NOT NULL,
    confidence_band VARCHAR(255) NOT NULL,
    headline LONGTEXT,
    highlights_summary LONGTEXT,
    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- PlanningAudit.java
CREATE TABLE planning_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    blueprint_id VARCHAR(255) NOT NULL UNIQUE,
    strategy_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    finding_count INT NOT NULL,
    warning_finding_count INT NOT NULL,
    reliable BIT(1) NOT NULL,
    confidence_overall DOUBLE NOT NULL,
    sequence_completeness DOUBLE NOT NULL,
    stage_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- PlanningHistory.java
CREATE TABLE planning_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    blueprint_id VARCHAR(255) NOT NULL UNIQUE,
    strategy_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    selected_strategy VARCHAR(255) NOT NULL,
    difficulty_progression VARCHAR(255) NOT NULL,
    stage_count INT NOT NULL,
    practice_position INT,
    assessment_position INT,
    revision_position INT,
    headline VARCHAR(1024),
    confidence_overall DOUBLE NOT NULL,
    sequence_completeness DOUBLE NOT NULL,
    planned_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- PromptVersion.java
CREATE TABLE prompt_versions (
    id BIGINT AUTO_INCREMENT NOT NULL,
    name VARCHAR(255) NOT NULL,
    version INT NOT NULL,
    content VARCHAR(4000) NOT NULL,
    active BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- QuizQuestion.java
CREATE TABLE quiz_questions (
    id BIGINT AUTO_INCREMENT NOT NULL,
    concept_id BIGINT NOT NULL,
    student_id BIGINT,
    type VARCHAR(255) NOT NULL,
    difficulty VARCHAR(255) NOT NULL,
    question_text VARCHAR(2000) NOT NULL,
    options_json VARCHAR(2000),
    correct_answer VARCHAR(1000),
    explanation VARCHAR(2000),
    style_tag VARCHAR(100),
    generated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ReasoningAudit.java
CREATE TABLE reasoning_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    reasoning_id VARCHAR(255) NOT NULL,
    context_id VARCHAR(255),
    student_id BIGINT,
    session_id BIGINT,
    confidence_overall DOUBLE NOT NULL,
    data_completeness DOUBLE NOT NULL,
    signal_consistency DOUBLE NOT NULL,
    prediction_reliability DOUBLE NOT NULL,
    reliable BIT(1) NOT NULL,
    finding_count INT NOT NULL,
    critical_finding_count INT NOT NULL,
    warning_finding_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ReasoningHistory.java
CREATE TABLE reasoning_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    reasoning_id VARCHAR(255) NOT NULL,
    context_id VARCHAR(255),
    student_id BIGINT,
    session_id BIGINT,
    headline VARCHAR(500),
    current_learning_state VARCHAR(255) NOT NULL,
    learning_stability DOUBLE NOT NULL,
    knowledge_readiness DOUBLE NOT NULL,
    cognitive_readiness DOUBLE NOT NULL,
    memory_status VARCHAR(255) NOT NULL,
    confidence_overall DOUBLE NOT NULL,
    reasoned_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- RecommendationAudit.java
CREATE TABLE recommendation_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    recommendation_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    tutor_session_count INT NOT NULL,
    interaction_count INT NOT NULL,
    feedback_count INT NOT NULL,
    adaptation_count INT NOT NULL,
    analytics_insight_count INT NOT NULL,
    weak_concept_count INT NOT NULL,
    strong_concept_count INT NOT NULL,
    reason_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- RecommendationHistory.java
CREATE TABLE recommendation_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    recommendation_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    priority VARCHAR(255) NOT NULL,
    score_value DOUBLE NOT NULL,
    score_band VARCHAR(255) NOT NULL,
    confidence_value DOUBLE NOT NULL,
    confidence_band VARCHAR(255) NOT NULL,
    topic_count INT NOT NULL,
    practice_count INT NOT NULL,
    revision_count INT NOT NULL,
    resource_count INT NOT NULL,
    headline LONGTEXT,
    highlights_summary LONGTEXT,
    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ReflectionAudit.java
CREATE TABLE reflection_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    reflection_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    tutor_session_count INT NOT NULL,
    interaction_count INT NOT NULL,
    feedback_count INT NOT NULL,
    adaptation_count INT NOT NULL,
    insight_count INT NOT NULL,
    recommendation_id VARCHAR(255) NOT NULL,
    difficulty_id VARCHAR(255) NOT NULL,
    learning_path_id VARCHAR(255) NOT NULL,
    knowledge_gap_id VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ReflectionHistory.java
CREATE TABLE reflection_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    reflection_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    reflection_score_value DOUBLE NOT NULL,
    reflection_score_band VARCHAR(255) NOT NULL,
    decision_quality_value DOUBLE NOT NULL,
    recommendation_effectiveness_value DOUBLE NOT NULL,
    difficulty_effectiveness_value DOUBLE NOT NULL,
    learning_path_effectiveness_value DOUBLE NOT NULL,
    goal_achievement_value DOUBLE NOT NULL,
    learning_effectiveness_value DOUBLE NOT NULL,
    confidence_value DOUBLE NOT NULL,
    confidence_band VARCHAR(255) NOT NULL,
    strength_count INT NOT NULL,
    weakness_count INT NOT NULL,
    improvement_opportunity_count INT NOT NULL,
    headline LONGTEXT,
    highlights_summary LONGTEXT,
    generated_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- StrategyAudit.java
CREATE TABLE strategy_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    strategy_id VARCHAR(255) NOT NULL,
    diagnosis_id VARCHAR(255),
    student_id BIGINT,
    session_id BIGINT,
    confidence_overall DOUBLE NOT NULL,
    diagnosis_reliability DOUBLE NOT NULL,
    ranking_margin DOUBLE NOT NULL,
    reliable BIT(1) NOT NULL,
    candidate_count INT NOT NULL,
    finding_count INT NOT NULL,
    warning_finding_count INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- StrategyHistory.java
CREATE TABLE strategy_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    strategy_id VARCHAR(255) NOT NULL,
    diagnosis_id VARCHAR(255),
    student_id BIGINT,
    session_id BIGINT,
    selected_strategy VARCHAR(255) NOT NULL,
    ranking_score DOUBLE NOT NULL,
    selection_reason VARCHAR(1000),
    headline VARCHAR(500),
    confidence_overall DOUBLE NOT NULL,
    diagnosis_reliability DOUBLE NOT NULL,
    ranking_margin DOUBLE NOT NULL,
    selected_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Student.java
CREATE TABLE students (
    id BIGINT AUTO_INCREMENT NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    learning_style VARCHAR(255),
    preferred_language VARCHAR(255),
    favorite_example_domain VARCHAR(255),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- StudentBehavior.java
CREATE TABLE student_behaviors (
    id BIGINT AUTO_INCREMENT NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    concept_id BIGINT,
    timestamp DATETIME(6) NOT NULL,
    source VARCHAR(255) NOT NULL,
    attempt_count INT,
    hint_level INT,
    quiz_score DOUBLE,
    verification_score DOUBLE,
    mastery_score DOUBLE,
    difficulty_level VARCHAR(255),
    time_spent_seconds INT,
    reasoning_length INT,
    confidence_score DOUBLE,
    shortcut_probability DOUBLE,
    learning_style VARCHAR(255),
    behavior_prediction VARCHAR(255),
    decision_taken VARCHAR(255),
    next_recommendation VARCHAR(1000),
    response_time_ms BIGINT,
    transfer_question_score DOUBLE,
    misconception_detected VARCHAR(2000),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE INDEX idx_behavior_student ON student_behaviors (student_id);
CREATE INDEX idx_behavior_session ON student_behaviors (session_id);
CREATE INDEX idx_behavior_concept ON student_behaviors (concept_id);

-- StudentConceptMastery.java
CREATE TABLE student_concept_mastery (
    id BIGINT AUTO_INCREMENT NOT NULL,
    student_id BIGINT NOT NULL,
    concept_id BIGINT NOT NULL,
    mastery_score DOUBLE NOT NULL,
    last_practiced DATETIME(6),
    attempts INT NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- StudentLearningProfile.java
CREATE TABLE student_learning_profiles (
    id BIGINT AUTO_INCREMENT NOT NULL,
    student_id BIGINT NOT NULL UNIQUE,
    learning_style VARCHAR(255),
    reasoning_score DOUBLE,
    memory_retention_score DOUBLE,
    confidence_trend DOUBLE,
    motivation_score DOUBLE,
    persistence_score DOUBLE,
    average_hint_usage DOUBLE,
    average_attempts DOUBLE,
    learning_velocity DOUBLE,
    study_frequency DOUBLE,
    favorite_example_type VARCHAR(255),
    strong_concepts_csv VARCHAR(2000),
    weak_concepts_csv VARCHAR(2000),
    mastery_trend DOUBLE,
    average_quiz_score DOUBLE,
    average_verification_score DOUBLE,
    forgetting_rate DOUBLE,
    last_updated DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- TimelineEvent.java
CREATE TABLE timeline_events (
    id BIGINT AUTO_INCREMENT NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    timestamp DATETIME(6) NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    concept VARCHAR(255),
    difficulty VARCHAR(255),
    confidence DOUBLE,
    icon VARCHAR(255),
    color VARCHAR(255),
    metadata VARCHAR(1000),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE INDEX idx_timeline_student ON timeline_events (student_id);
CREATE INDEX idx_timeline_session ON timeline_events (session_id);

-- TutorAudit.java
CREATE TABLE tutor_audit (
    id BIGINT AUTO_INCREMENT NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    action_count INT NOT NULL,
    final_status VARCHAR(255) NOT NULL,
    completion_percentage DOUBLE NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- TutorHistory.java
CREATE TABLE tutor_history (
    id BIGINT AUTO_INCREMENT NOT NULL,
    tutor_session_id VARCHAR(255) NOT NULL UNIQUE,
    execution_plan_id VARCHAR(255) NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    final_status VARCHAR(255) NOT NULL,
    total_steps INT NOT NULL,
    current_step_at_end INT NOT NULL,
    completion_percentage DOUBLE NOT NULL,
    started_at DATETIME(6) NOT NULL,
    ended_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- TutoringMessage.java
CREATE TABLE tutoring_messages (
    id BIGINT AUTO_INCREMENT NOT NULL,
    session_id BIGINT NOT NULL,
    role VARCHAR(255) NOT NULL,
    message VARCHAR(4000) NOT NULL,
    intent VARCHAR(255) NOT NULL,
    misconception VARCHAR(2000),
    timestamp DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- TutoringSession.java
CREATE TABLE tutoring_sessions (
    id BIGINT AUTO_INCREMENT NOT NULL,
    student_id BIGINT NOT NULL,
    concept_id BIGINT NOT NULL,
    status VARCHAR(255) NOT NULL,
    hint_level INT NOT NULL,
    attempt_count INT NOT NULL,
    verification_round INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

