package com.smart.tutor.knowledgegap;

import java.util.Objects;

public record KnowledgeGap(Type type, String conceptName, Long conceptId, KnowledgeGapScore severity,
                            KnowledgeGapConfidence confidence, String reason) {

    public KnowledgeGap {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(conceptName, "conceptName");
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(reason, "reason");
        if (conceptName.isBlank()) {
            throw new IllegalArgumentException("conceptName must not be blank");
        }
        if (reason.isBlank()) {
            throw new IllegalArgumentException("reason must not be blank");
        }
    }

    public static KnowledgeGap of(Type type, String conceptName, Long conceptId, KnowledgeGapScore severity,
                                   KnowledgeGapConfidence confidence, String reason) {
        return new KnowledgeGap(type, conceptName, conceptId, severity, confidence, reason);
    }

    public enum Type {
        MISSING_CONCEPT, WEAK_CONCEPT, PREREQUISITE_GAP, INCOMPLETE_MASTERY, FORGOTTEN_CONCEPT,
        DEPENDENCY_FAILURE, REPEATED_MISTAKE, REVISION_NEEDED
    }
}
