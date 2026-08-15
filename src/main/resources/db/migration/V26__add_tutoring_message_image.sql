-- TutoringMessage.java: optional visual aid attached to an AI message
-- (see ImageLookupService / TutoringService#attachVisualAid).
ALTER TABLE tutoring_messages
    ADD COLUMN image_url VARCHAR(1000) NULL,
    ADD COLUMN image_alt VARCHAR(500) NULL,
    ADD COLUMN image_attribution_url VARCHAR(1000) NULL;