package com.smart.tutor.knowledgegap;

import java.util.Objects;

public record KnowledgeGapReason(KnowledgeGapCategory category, String code, String description) {

    public KnowledgeGapReason {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(description, "description");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
    }

    public static KnowledgeGapReason of(KnowledgeGapCategory category, String code, String description) {
        return new KnowledgeGapReason(category, code, description);
    }
}
