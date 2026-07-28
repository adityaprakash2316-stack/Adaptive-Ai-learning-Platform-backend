package com.smart.tutor.educationalintelligence.service;

import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSnapshot;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSummary;

import java.util.List;

public interface EducationalIntelligenceService {

    /**
     * Builds a fresh {@link EducationalIntelligenceProfile}, persists a history row for it, records
     * metrics, and publishes lifecycle events. Backs {@code POST /build/{studentId}}.
     */
    EducationalIntelligenceProfile build(Long studentId);

    /**
     * Builds the same profile fresh from current upstream data, but persists nothing and publishes
     * no events. Backs {@code GET /{studentId}}.
     */
    EducationalIntelligenceProfile preview(Long studentId);

    /**
     * Returns every previously built profile snapshot for a student, most recent first. Backs
     * {@code GET /history/{studentId}}.
     */
    List<EducationalIntelligenceSnapshot> historyForStudent(Long studentId);

    /**
     * Returns just the aggregated summary of the current profile. Backs {@code GET /summary/{studentId}}.
     */
    EducationalIntelligenceSummary summaryForStudent(Long studentId);
}
