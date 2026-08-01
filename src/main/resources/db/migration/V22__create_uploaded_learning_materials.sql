-- Learning Planner Mode 3: Upload College Material.
--
-- Design note: this does NOT introduce separate LearningDocument/DocumentTopic
-- tables. V21 already created `subjects`/`chapters`/`topics`, and those are
-- exactly "a subject broken into chapters broken into topics" -- the same
-- structure a parsed document needs to expose. Splitting that into a second,
-- parallel set of document-only entities would mean every downstream
-- consumer (SemesterLearningController's chapter/topic browsing, the
-- dashboard's "recent topics", topic launch -> tutoring handoff) would need
-- to know about two incompatible topic shapes instead of one. So an upload
-- creates one real `subjects` row (named after the document, or reused if
-- the extraction matched an existing subject) plus real `chapters`/`topics`
-- rows with source='UPLOADED_MATERIAL' -- this table's only job is tracking
-- the upload itself (file, extracted text, processing status) and pointing
-- at the subject it produced.
CREATE TABLE uploaded_learning_materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    subject_id BIGINT, -- set once analysis completes
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(20) NOT NULL, -- PDF, PPTX, DOCX
    file_size_bytes BIGINT NOT NULL,
    extracted_text LONGTEXT,
    status VARCHAR(20) NOT NULL, -- PENDING, PROCESSING, ANALYZED, FAILED
    failure_reason VARCHAR(1000),
    chapter_count INT,
    topic_count INT,
    uploaded_at DATETIME NOT NULL,
    analyzed_at DATETIME,
    CONSTRAINT fk_uploaded_material_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_uploaded_material_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE INDEX idx_uploaded_materials_student ON uploaded_learning_materials(student_id);