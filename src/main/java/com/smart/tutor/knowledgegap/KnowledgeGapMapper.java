package com.smart.tutor.knowledgegap;

import com.smart.tutor.knowledgegap.dto.KnowledgeGapDTO;
import org.springframework.stereotype.Component;

@Component
public class KnowledgeGapMapper {

    public KnowledgeGapDTO toDto(KnowledgeGapReport report) {
        return new KnowledgeGapDTO(
                report.gapId(),
                report.studentId(),
                report.missingConcepts(),
                report.weakConcepts(),
                report.prerequisiteGaps(),
                report.masteryGaps(),
                report.forgottenConcepts(),
                report.revisionNeeds(),
                report.dependencyAnalysis(),
                report.severity().value(),
                report.severity().band(),
                report.confidence().value(),
                report.confidence().band(),
                report.recommendedRevisionAreas(),
                report.summary().headline(),
                report.summary().highlights(),
                report.timestamp());
    }
}
