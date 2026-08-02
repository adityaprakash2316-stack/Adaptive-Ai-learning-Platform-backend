-- Learning Planner: Semester Profile (Mode 2 catalog metadata) and Custom
-- Roadmap (Mode 4). Learn Any Topic (Mode 1) and semester subject/chapter/
-- topic browsing itself need no new tables -- they reuse `concepts` (V1)
-- and `subjects`/`chapters`/`topics` (V21) respectively.

-- Extends `subjects` (V21) with catalog metadata (code/semester/description)
-- that Mode 2's subject catalog needs but V21 never required, since V21 was
-- previously only ever populated automatically by Mode 3 uploads.
ALTER TABLE subjects
    ADD COLUMN code VARCHAR(50) NULL AFTER name,
    ADD COLUMN semester_number INT NULL AFTER code,
    ADD COLUMN description VARCHAR(2000) NULL AFTER semester_number;

-- One row per student: the academic profile shown on the Learning
-- Planner's Semester Profile panel.
CREATE TABLE student_academic_profiles (
    student_id BIGINT NOT NULL,
    current_semester INT,
    branch VARCHAR(255),
    course VARCHAR(255),
    academic_year VARCHAR(50),

    PRIMARY KEY (student_id),

    CONSTRAINT fk_academic_profile_student FOREIGN KEY (student_id) REFERENCES students(id)
);

-- A student's CURRENT / SELECTED / FAVORITE subjects. Many-to-many between
-- students and subjects, tagged with which relation it represents; a
-- student can hold all three relation types against the same subject.
CREATE TABLE student_subject_relations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    relation_type VARCHAR(20) NOT NULL, -- CURRENT, SELECTED, FAVORITE

    PRIMARY KEY (id),

    CONSTRAINT fk_subject_relation_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_subject_relation_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),

    UNIQUE KEY uk_student_subject_relation (student_id, subject_id, relation_type),
    INDEX idx_subject_relations_student (student_id)
);

-- Learning Planner Mode 4: Custom Roadmap. A student-authored ordered list
-- of topic names; each node lazily gets a Concept (and becomes launchable
-- into tutoring) on first launch, the same lazy pattern Topic (V21) uses.
CREATE TABLE custom_roadmaps (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_custom_roadmap_student FOREIGN KEY (student_id) REFERENCES students(id),

    INDEX idx_custom_roadmaps_student (student_id)
);

CREATE TABLE roadmap_nodes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    roadmap_id BIGINT NOT NULL,
    topic_name VARCHAR(255) NOT NULL,
    concept_id BIGINT, -- set once the node is first launched into tutoring
    position INT NOT NULL,
    status VARCHAR(20) NOT NULL, -- NOT_STARTED, IN_PROGRESS, COMPLETED

    PRIMARY KEY (id),

    CONSTRAINT fk_roadmap_node_roadmap FOREIGN KEY (roadmap_id) REFERENCES custom_roadmaps(id),
    CONSTRAINT fk_roadmap_node_concept FOREIGN KEY (concept_id) REFERENCES concepts(id),

    INDEX idx_roadmap_nodes_roadmap (roadmap_id)
);