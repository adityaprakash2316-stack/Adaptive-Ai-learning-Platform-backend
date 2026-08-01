-- Core "subject broken into chapters broken into topics" structure.
-- This is what Learning Planner Mode 3 (V22's uploaded_learning_materials)
-- and any future subject/chapter/topic browsing feature build on top of.
--
-- Deliberately separate from `concepts` (V1): a Concept is a single
-- teachable unit already wired into tutoring/mastery tracking, whereas a
-- Topic here is a lighter planning-level node that only becomes a Concept
-- lazily, on first launch into tutoring (see DocumentUploadService's
-- javadoc). Keeping them separate avoids overloading `concepts` with a
-- subject/chapter hierarchy it was never designed to carry.
CREATE TABLE subjects (
    id BIGINT NOT NULL AUTO_INCREMENT,

    name VARCHAR(255) NOT NULL,

    PRIMARY KEY (id),

    UNIQUE KEY uk_subjects_name (name)
);

CREATE TABLE chapters (
    id BIGINT NOT NULL AUTO_INCREMENT,

    subject_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    unit_number INT NOT NULL,
    description VARCHAR(2000),

    PRIMARY KEY (id),

    CONSTRAINT fk_chapters_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),

    INDEX idx_chapters_subject_id (subject_id)
);

CREATE TABLE topics (
    id BIGINT NOT NULL AUTO_INCREMENT,

    chapter_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    difficulty VARCHAR(20) NOT NULL, -- EASY, MEDIUM, HARD
    source VARCHAR(30) NOT NULL, -- MANUAL, UPLOADED_MATERIAL

    PRIMARY KEY (id),

    CONSTRAINT fk_topics_chapter FOREIGN KEY (chapter_id) REFERENCES chapters(id),

    INDEX idx_topics_chapter_id (chapter_id)
);