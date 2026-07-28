package com.smart.tutor.service.feature;

import com.smart.tutor.event.BehaviorEventPublisher;
import com.smart.tutor.event.FeatureExtractedEvent;
import com.smart.tutor.event.FeatureStoreUpdatedEvent;
import com.smart.tutor.model.StudentBehavior;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Feature Extractor (Phase 2, Chapter 5 prep -- now a pipeline orchestrator).
 *
 * Converts raw StudentBehavior rows into normalized numeric FeatureVectors
 * -- the bridge described in the roadmap between the behavior log and
 * whatever Phase 3 eventually trains on. As of Priority 5 this class no
 * longer does calculation, normalization, or validation itself; it just
 * runs FeatureCalculator -> FeatureNormalizer -> FeatureValidator in
 * sequence and packages the result, so each stage stays independently
 * testable and reusable (e.g. FeatureStoreService can re-validate a
 * stored vector without going back through calculation).
 *
 * The public API (extract / extractBatch) is unchanged from before the
 * split -- FeatureStoreService and DatasetExportService did not need to
 * change to pick up the pipeline refactor.
 */
@Service
public class FeatureExtractorService {

    private final FeatureCalculator calculator;
    private final FeatureNormalizer normalizer;
    private final FeatureValidator validator;
    private final BehaviorEventPublisher eventPublisher;

    public FeatureExtractorService(FeatureCalculator calculator,
                                    FeatureNormalizer normalizer,
                                    FeatureValidator validator,
                                    BehaviorEventPublisher eventPublisher) {
        this.calculator = calculator;
        this.normalizer = normalizer;
        this.validator = validator;
        this.eventPublisher = eventPublisher;
    }

    /** Runs one StudentBehavior row through the full pipeline and publishes FeatureExtractedEvent. */
    public FeatureVector extract(StudentBehavior behavior) {
        Map<String, Double> raw = calculator.calculate(behavior);
        Map<String, Double> normalized = normalizer.normalize(raw);
        FeatureValidationResult result = validator.validate(normalized);

        FeatureVector vector = new FeatureVector(
                behavior.getStudentId(), behavior.getId(), normalized, result.qualityScore());

        eventPublisher.publishFeatureExtracted(new FeatureExtractedEvent(
                behavior.getStudentId(), behavior.getId(), normalized.size(), LocalDateTime.now()));

        return vector;
    }

    /**
     * Extracts a batch and publishes one FeatureStoreUpdatedEvent for the
     * whole batch (in addition to the per-row FeatureExtractedEvent each
     * extract() call already fires). {@code scopeStudentId} should be the
     * single student's id for a student-scoped batch, or null for a
     * platform-wide batch -- it is not inferred from the rows themselves
     * since a platform batch may span many students.
     */
    public List<FeatureVector> extractBatch(List<StudentBehavior> behaviors, Long scopeStudentId) {
        List<FeatureVector> vectors = behaviors.stream().map(this::extract).toList();
        eventPublisher.publishFeatureStoreUpdated(
                new FeatureStoreUpdatedEvent(scopeStudentId, vectors.size(), LocalDateTime.now()));
        return vectors;
    }
}
