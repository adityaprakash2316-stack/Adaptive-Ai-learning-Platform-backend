package com.smart.tutor.knowledgegap;

import java.util.Objects;

public record KnowledgeGapResult(KnowledgeGapProfile profile) {
    public KnowledgeGapResult {
        Objects.requireNonNull(profile, "profile");
    }
}
