-- Links Study Planner items to the real syllabus (subjects/chapters/topics
-- from V21), so a generated plan schedules real topics instead of
-- freeform text, and "Start" on a plan item can launch the exact same
-- tutoring session SemesterLearningController#launchTopic already builds.
ALTER TABLE study_plan_items ADD COLUMN topic_id BIGINT NULL;

CREATE INDEX idx_study_plan_items_topic ON study_plan_items (topic_id);

-- One fixed, always-available Concept for open-ended "ask anything"
-- AI Tutor chat that isn't tied to a specific syllabus topic. Every
-- TutoringController session still requires a conceptId (see
-- StartSessionRequest) - this gives the frontend a stable id to start a
-- general chat with instead of needing a real syllabus topic first.
INSERT IGNORE INTO concepts (name, description, difficulty, subject)
VALUES (
    'General Q&A',
    'Open-ended question and answer session with the AI tutor, not tied to a specific syllabus topic.',
    'MEDIUM',
    'general'
);