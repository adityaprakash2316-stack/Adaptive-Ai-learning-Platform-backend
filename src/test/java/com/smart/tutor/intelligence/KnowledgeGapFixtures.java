package com.smart.tutor.intelligence;

import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.knowledgegap.KnowledgeGapSummary;

import java.time.LocalDateTime;
import java.util.List;

public final class KnowledgeGapFixtures {

    private KnowledgeGapFixtures() {
    }

    public static KnowledgeGapReport report(Long studentId) {
        return new KnowledgeGapReport("gap-1", studentId, List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), KnowledgeGapScore.of(0.3), KnowledgeGapConfidence.of(0.6), List.of(),
                new KnowledgeGapSummary("Gap headline", List.of()), LocalDateTime.now());
    }
}
