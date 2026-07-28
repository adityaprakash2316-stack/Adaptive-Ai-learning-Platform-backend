package com.smart.tutor.service.behavior;

import com.smart.tutor.event.BehaviorEventPublisher;
import com.smart.tutor.event.DatasetExportedEvent;
import com.smart.tutor.event.DatasetValidatedEvent;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.repository.StudentBehaviorRepository;
import com.smart.tutor.service.feature.FeatureExtractorService;
import com.smart.tutor.service.feature.FeatureSchema;
import com.smart.tutor.service.feature.FeatureVector;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Dataset Export Service (Phase 2, Module 9).
 *
 * Flattens StudentBehavior rows into CSV (or a JSON array) so this
 * dataset can actually be pulled out and used to train Phase 3's neural
 * network -- this is the endpoint of the pipeline described in the
 * project roadmap: Behavior Logger -> Student Behavior Database ->
 * ... -> Dataset Export.
 *
 * Every row that goes through BehaviorValidator (Module 10) before
 * persistence, so nothing extra is filtered out here -- this exports
 * exactly what's in the table.
 */
@Service
public class DatasetExportService {

    private static final String[] COLUMNS = {
            "id", "studentId", "sessionId", "conceptId", "timestamp", "source",
            "attemptCount", "hintLevel", "quizScore", "verificationScore", "masteryScore",
            "difficultyLevel", "timeSpentSeconds", "reasoningLength", "confidenceScore",
            "shortcutProbability", "learningStyle", "behaviorPrediction", "decisionTaken",
            "nextRecommendation", "responseTime", "transferQuestionScore", "misconceptionDetected"
    };

    private static final String[] FEATURE_COLUMNS = {
            "studentId", "behaviorId", "attemptCount", "hintLevel", "quizScore", "verificationScore",
            "masteryScore", "timeSpentSeconds", "reasoningLength", "confidenceScore",
            "shortcutProbability", "transferQuestionScore", "responseTimeMs", "qualityScore"
    };

    private final StudentBehaviorRepository behaviorRepository;
    private final FeatureExtractorService featureExtractorService;
    private final BehaviorEventPublisher eventPublisher;

    public DatasetExportService(StudentBehaviorRepository behaviorRepository,
                                 FeatureExtractorService featureExtractorService,
                                 BehaviorEventPublisher eventPublisher) {
        this.behaviorRepository = behaviorRepository;
        this.featureExtractorService = featureExtractorService;
        this.eventPublisher = eventPublisher;
    }

    public String exportAllAsCsv() {
        List<StudentBehavior> rows = behaviorRepository.findAll();
        publishExportEvents("ALL", null, rows, "RAW_CSV");
        return toCsv(rows);
    }

    public String exportStudentAsCsv(Long studentId) {
        List<StudentBehavior> rows = behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId);
        publishExportEvents("STUDENT", studentId, rows, "RAW_CSV");
        return toCsv(rows);
    }

    /**
     * Phase 2, Chapter 5 prep: same rows as exportAllAsCsv, but flattened
     * through FeatureExtractorService first so the file contains normalized
     * numeric features instead of raw entity fields. This is what a future
     * training pipeline would actually consume.
     */
    public String exportFeaturesAsCsv() {
        List<StudentBehavior> rows = behaviorRepository.findAll();
        List<FeatureVector> vectors = featureExtractorService.extractBatch(rows, null);
        publishExportEvents("ALL", null, rows, "FEATURE_CSV");
        return featuresToCsv(vectors);
    }

    public String exportStudentFeaturesAsCsv(Long studentId) {
        List<StudentBehavior> rows = behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId);
        List<FeatureVector> vectors = featureExtractorService.extractBatch(rows, studentId);
        publishExportEvents("STUDENT", studentId, rows, "FEATURE_CSV");
        return featuresToCsv(vectors);
    }

    /**
     * Dataset Metadata (Phase 2, Priority 4). Same underlying rows as
     * exportFeaturesAsCsv, but returns the metadata bundle instead of the
     * CSV body -- callers that want both call the CSV export and this in
     * the same request cycle (the metadata computation is cheap relative
     * to the extraction it reuses).
     */
    public DatasetMetadata datasetMetadata() {
        List<StudentBehavior> rows = behaviorRepository.findAll();
        List<FeatureVector> vectors = featureExtractorService.extractBatch(rows, null);
        return buildMetadata("ALL", null, rows, vectors);
    }

    public DatasetMetadata studentDatasetMetadata(Long studentId) {
        List<StudentBehavior> rows = behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId);
        List<FeatureVector> vectors = featureExtractorService.extractBatch(rows, studentId);
        return buildMetadata("STUDENT", studentId, rows, vectors);
    }

    private DatasetMetadata buildMetadata(String scope, Long studentId, List<StudentBehavior> rows, List<FeatureVector> vectors) {
        DatasetStatistics statistics = DatasetStatistics.compute(rows, vectors);
        return new DatasetMetadata(
                scope, studentId, DatasetVersion.generate(FeatureSchema.SCHEMA_VERSION), LocalDateTime.now(),
                rows.size(), FeatureSchema.featureCount(), FeatureSchema.SCHEMA_VERSION,
                statistics.averageQualityScore(), "system", statistics);
    }

    /**
     * Publishes DatasetExportedEvent plus a lightweight completeness check
     * (DatasetValidatedEvent) counting rows with no outcome signal at all
     * -- see the javadoc on DatasetValidatedEvent for why this isn't a
     * BehaviorValidator re-run.
     */
    private void publishExportEvents(String scope, Long studentId, List<StudentBehavior> rows, String format) {
        eventPublisher.publishDatasetExported(new DatasetExportedEvent(scope, studentId, rows.size(), format, LocalDateTime.now()));

        int thinRows = (int) rows.stream()
                .filter(b -> b.getQuizScore() == null && b.getVerificationScore() == null && b.getTransferQuestionScore() == null)
                .count();
        eventPublisher.publishDatasetValidated(new DatasetValidatedEvent(scope, studentId, rows.size(), thinRows, LocalDateTime.now()));
    }

    private String featuresToCsv(List<FeatureVector> vectors) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", FEATURE_COLUMNS)).append("\n");
        for (FeatureVector v : vectors) {
            Map<String, Double> f = v.features();
            sb.append(csvField(v.studentId())).append(",").append(csvField(v.behaviorId()));
            for (int i = 2; i < FEATURE_COLUMNS.length - 1; i++) {
                Double value = f.get(FEATURE_COLUMNS[i]);
                sb.append(",").append(csvField(value));
            }
            sb.append(",").append(csvField(v.qualityScore()));
            sb.append("\n");
        }
        return sb.toString();
    }

    private String toCsv(List<StudentBehavior> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", COLUMNS)).append("\n");
        for (StudentBehavior b : rows) {
            sb.append(csvField(b.getId()))
              .append(",").append(csvField(b.getStudentId()))
              .append(",").append(csvField(b.getSessionId()))
              .append(",").append(csvField(b.getConceptId()))
              .append(",").append(csvField(b.getTimestamp()))
              .append(",").append(csvField(b.getSource()))
              .append(",").append(csvField(b.getAttemptCount()))
              .append(",").append(csvField(b.getHintLevel()))
              .append(",").append(csvField(b.getQuizScore()))
              .append(",").append(csvField(b.getVerificationScore()))
              .append(",").append(csvField(b.getMasteryScore()))
              .append(",").append(csvField(b.getDifficultyLevel()))
              .append(",").append(csvField(b.getTimeSpentSeconds()))
              .append(",").append(csvField(b.getReasoningLength()))
              .append(",").append(csvField(b.getConfidenceScore()))
              .append(",").append(csvField(b.getShortcutProbability()))
              .append(",").append(csvField(b.getLearningStyle()))
              .append(",").append(csvField(b.getBehaviorPrediction()))
              .append(",").append(csvField(b.getDecisionTaken()))
              .append(",").append(csvField(b.getNextRecommendation()))
              .append(",").append(csvField(b.getResponseTime()))
              .append(",").append(csvField(b.getTransferQuestionScore()))
              .append(",").append(csvField(b.getMisconceptionDetected()))
              .append("\n");
        }
        return sb.toString();
    }

    /** Quotes and escapes any field that might contain a comma, quote, or newline; leaves blanks for null. */
    private String csvField(Object value) {
        if (value == null) return "";
        String s = value.toString();
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
