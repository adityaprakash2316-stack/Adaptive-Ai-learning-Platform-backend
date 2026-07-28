-- Phase 9D follow-up: Memory Intelligence (importance scoring, forgetting,
-- consolidation). Additive only -- no existing column is changed or
-- removed, and every existing row gets a safe default (ACTIVE, importance
-- 0.5 = the "PREFERENCE_OBSERVED" baseline weight, since we cannot know
-- retroactively which event type produced pre-migration rows' importance
-- without re-deriving it; MemoryImportanceScorer only computes importance
-- for newly-created rows going forward). See docs/MEMORY_PLATFORM.md.

ALTER TABLE student_memory_entries
    ADD COLUMN importance DOUBLE NOT NULL DEFAULT 0.5,
    ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN consolidated_into_id BIGINT NULL,
    ADD CONSTRAINT fk_memory_consolidated_into
        FOREIGN KEY (consolidated_into_id) REFERENCES student_memory_entries (id);

-- Every read path (recentHistory/resumeContext/search) now filters on
-- status = 'ACTIVE' by default -- this index makes that filter, combined
-- with the existing student_id scoping, cheap.
CREATE INDEX idx_memory_student_status ON student_memory_entries (student_id, status);

-- MemoryConsolidationService groups candidates by (student, concept, event
-- type) to find repetitive/duplicate entries to merge.
CREATE INDEX idx_memory_student_concept_type ON student_memory_entries (student_id, concept_id, event_type);
