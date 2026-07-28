package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class KnowledgeGapEngine {

    private final KnowledgeGapManager manager;

    public KnowledgeGapEngine(KnowledgeGapManager manager) {
        this.manager = manager;
    }

    public KnowledgeGapResult detect(KnowledgeGapContext context) {
        Objects.requireNonNull(context, "context");
        KnowledgeGapProfile profile = manager.process(context);
        return new KnowledgeGapResult(profile);
    }
}
