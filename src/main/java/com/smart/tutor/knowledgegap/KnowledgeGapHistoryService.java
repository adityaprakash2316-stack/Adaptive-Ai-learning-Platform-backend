package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeGapHistoryService {

    private final KnowledgeGapHistoryRepository repository;

    public KnowledgeGapHistoryService(KnowledgeGapHistoryRepository repository) {
        this.repository = repository;
    }

    public KnowledgeGapHistory record(KnowledgeGapReport report) {
        KnowledgeGapHistory history = new KnowledgeGapHistory();
        history.setGapId(report.gapId());
        history.setStudentId(report.studentId());
        history.setSeverityValue(report.severity().value());
        history.setSeverityBand(report.severity().band().name());
        history.setConfidenceValue(report.confidence().value());
        history.setConfidenceBand(report.confidence().band().name());
        history.setMissingConceptCount(report.missingConcepts().size());
        history.setWeakConceptCount(report.weakConcepts().size());
        history.setPrerequisiteGapCount(report.prerequisiteGaps().size());
        history.setMasteryGapCount(report.masteryGaps().size());
        history.setForgottenConceptCount(report.forgottenConcepts().size());
        history.setRevisionNeedCount(report.revisionNeeds().size());
        history.setHeadline(report.summary().headline());
        history.setHighlights(report.summary().highlights());
        history.setRevisionAreas(report.recommendedRevisionAreas());
        history.setGeneratedAt(report.timestamp());
        return repository.save(history);
    }

    public List<KnowledgeGapHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<KnowledgeGapHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
