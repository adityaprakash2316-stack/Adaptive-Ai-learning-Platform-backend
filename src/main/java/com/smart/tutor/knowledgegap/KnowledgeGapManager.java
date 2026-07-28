package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class KnowledgeGapManager {

    private final KnowledgeGapAnalyzer analyzer;

    public KnowledgeGapManager(KnowledgeGapAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    public KnowledgeGapProfile process(KnowledgeGapContext context) {
        Objects.requireNonNull(context, "context");
        return analyzer.analyze(context);
    }
}
