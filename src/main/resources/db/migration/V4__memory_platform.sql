-- Phase 9D: cross-session student memory. Distinct from `conversation_history`
-- (per-turn dialogue transcript, tied to one conversation) -- this is a durable,
-- append-only record of significant learning events for a student that
-- persists across sessions, so "continue where we left off" is answerable.
-- See docs/MEMORY_PLATFORM.md.

-- StudentMemoryEntry.java (com.smart.tutor.memory.model)
CREATE TABLE student_memory_entries (
    id BIGINT AUTO_INCREMENT NOT NULL,
    student_id BIGINT NOT NULL,
    session_id BIGINT,
    concept_id BIGINT,
    event_type VARCHAR(32) NOT NULL,
    summary VARCHAR(1000) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_memory_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_memory_concept FOREIGN KEY (concept_id) REFERENCES concepts (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_memory_student_created ON student_memory_entries (student_id, created_at);
CREATE INDEX idx_memory_student_event_type ON student_memory_entries (student_id, event_type);
