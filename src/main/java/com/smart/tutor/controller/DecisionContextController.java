package com.smart.tutor.controller;

import com.smart.tutor.decisioncontext.DecisionContextMetrics;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.decisioncontext.dto.BuildDecisionContextRequest;
import com.smart.tutor.decisioncontext.dto.ValidateDecisionContextRequest;
import com.smart.tutor.decisioncontext.dto.ValidatedDecisionContextResponse;
import com.smart.tutor.decisioncontext.health.ContextHealthReport;
import com.smart.tutor.decisioncontext.health.ContextHealthService;
import com.smart.tutor.decisioncontext.observability.ContextMetricsReport;
import com.smart.tutor.decisioncontext.observability.ContextObservabilityService;
import com.smart.tutor.decisioncontext.pipeline.DecisionContextPipeline;
import com.smart.tutor.decisioncontext.pipeline.PipelineResult;
import com.smart.tutor.decisioncontext.snapshot.DecisionContextSnapshot;
import com.smart.tutor.decisioncontext.snapshot.SnapshotService;
import com.smart.tutor.decisioncontext.version.ContextVersion;
import com.smart.tutor.decisioncontext.version.ContextVersionService;
import com.smart.tutor.mapper.FeatureStoreMapper;
import com.smart.tutor.model.DecisionContextAuditRecord;
import com.smart.tutor.model.FeatureStore;
import com.smart.tutor.prediction.PredictionResponse;
import com.smart.tutor.prediction.PredictionService;
import com.smart.tutor.repository.FeatureStoreRepository;
import com.smart.tutor.service.feature.FeatureSchema;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Decision Context Controller (Chapter 9A).
 *
 * No business logic here -- same rule every controller in this codebase
 * follows (see TimelineController's own javadoc). Calls PredictionService
 * to get a fresh PredictionResponse when needed, then delegates
 * everything else to DecisionContextService/DecisionContextMetrics/
 * DecisionContextAudit (and, for the Chapter 9A hardening pass, to
 * DecisionContextPipeline/ContextHealthService/ContextObservabilityService/
 * SnapshotService/ContextVersionService). Never returns a "decision" or
 * "action" -- every response here is a {@link ValidatedDecisionContextResponse},
 * a {@link PipelineResult}, a health/metrics/version report, or an audit
 * trail; Chapter 9B is out of scope.
 */
@RestController
@RequestMapping("/api/v1/decision/context")
@CrossOrigin(origins = "*")
public class DecisionContextController {

    private final DecisionContextService decisionContextService;
    private final PredictionService predictionService;
    private final DecisionContextMetrics metrics;
    private final com.smart.tutor.decisioncontext.DecisionContextAudit audit;
    private final FeatureStoreRepository featureStoreRepository;
    private final FeatureStoreMapper featureStoreMapper;

    // Chapter 9A production hardening -- new collaborators, additive only (see each class's
    // own javadoc for why these live alongside, rather than inside, the classes above).
    private final DecisionContextPipeline pipeline;
    private final ContextHealthService healthService;
    private final ContextObservabilityService observabilityService;
    private final SnapshotService snapshotService;
    private final ContextVersionService versionService;

    public DecisionContextController(DecisionContextService decisionContextService,
                                      PredictionService predictionService,
                                      DecisionContextMetrics metrics,
                                      com.smart.tutor.decisioncontext.DecisionContextAudit audit,
                                      FeatureStoreRepository featureStoreRepository,
                                      FeatureStoreMapper featureStoreMapper,
                                      DecisionContextPipeline pipeline,
                                      ContextHealthService healthService,
                                      ContextObservabilityService observabilityService,
                                      SnapshotService snapshotService,
                                      ContextVersionService versionService) {
        this.decisionContextService = decisionContextService;
        this.predictionService = predictionService;
        this.metrics = metrics;
        this.audit = audit;
        this.featureStoreRepository = featureStoreRepository;
        this.featureStoreMapper = featureStoreMapper;
        this.pipeline = pipeline;
        this.healthService = healthService;
        this.observabilityService = observabilityService;
        this.snapshotService = snapshotService;
        this.versionService = versionService;
    }

    /** Builds (or reuses, on a cache hit) a validated DecisionContext for one student,
     * optionally scoped to a session. Gets a fresh PredictionResponse first via
     * PredictionService -- either from the caller-supplied feature map, or, if
     * omitted, from the student/session's latest Feature Store row. */
    @PostMapping("/build")
    public ResponseEntity<ValidatedDecisionContextResponse> build(@RequestBody BuildDecisionContextRequest request) {
        Map<String, Double> features = request.getFeatures() != null
                ? request.getFeatures()
                : latestFeatureVector(request.getStudentId(), request.getSessionId());

        if (features == null || features.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        PredictionResponse prediction = predictionService.predict(
                features, request.getStudentId(), request.getSessionId(), request.getModelVersion());

        ValidatedDecisionContextResponse response =
                decisionContextService.buildAndValidate(request.getStudentId(), request.getSessionId(), prediction);
        return ResponseEntity.ok(response);
    }

    /** Re-validates the most recently built-or-served DecisionContext for a student
     * without rebuilding it from scratch. */
    @PostMapping("/validate")
    public ResponseEntity<ValidatedDecisionContextResponse> validate(@RequestBody ValidateDecisionContextRequest request) {
        return decisionContextService.revalidateLatest(request.getStudentId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Latest cached/audited context for a student -- re-validates the most recently
     * built context in-memory rather than reconstructing it from raw inputs. */
    @GetMapping("/{studentId}")
    public ResponseEntity<ValidatedDecisionContextResponse> forStudent(@PathVariable Long studentId) {
        return decisionContextService.latestForStudent(studentId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/metrics")
    public DecisionContextMetrics.MetricsSnapshot metrics() {
        return metrics.snapshot();
    }

    /** Recent audit rows, filterable by studentId or sessionId, matching TimelineController's
     * split between per-student and per-session reads. Neither param given -> most recent
     * rows overall. */
    @GetMapping("/audit")
    public List<DecisionContextAuditRecord> auditTrail(@RequestParam(required = false) Long studentId,
                                                         @RequestParam(required = false) Long sessionId) {
        if (studentId != null) {
            return audit.forStudent(studentId);
        }
        if (sessionId != null) {
            return audit.forSession(sessionId);
        }
        return audit.recent();
    }

    // ===================== Chapter 9A production hardening endpoints =====================

    /** Runs the full explicit nine-step pipeline (see {@link DecisionContextPipeline}) --
     * Collect/Assemble -&gt; Validate -&gt; Policy -&gt; Rules -&gt; Health Check -&gt; Cache -&gt; Audit -&gt;
     * Snapshot -&gt; Return -- for one student/session, and returns every report it produced
     * along with per-step timing. Distinct from {@code /build}, which uses the pre-existing
     * {@code DecisionContextService} pipeline; see {@link DecisionContextPipeline}'s own
     * javadoc for why both exist side by side. */
    @PostMapping("/pipeline")
    public ResponseEntity<PipelineResult> runPipeline(@RequestBody BuildDecisionContextRequest request) {
        Map<String, Double> features = request.getFeatures() != null
                ? request.getFeatures()
                : latestFeatureVector(request.getStudentId(), request.getSessionId());

        if (features == null || features.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        PredictionResponse prediction = predictionService.predict(
                features, request.getStudentId(), request.getSessionId(), request.getModelVersion());

        return ResponseEntity.ok(pipeline.run(request.getStudentId(), request.getSessionId(), prediction));
    }

    /** Context Health Engine: score + missing components + integrity findings + warnings/
     * recommendations for the most recently built-or-served context for a student. Reads the
     * raw DecisionContext straight off {@code DecisionContextService#latestContextForStudent}
     * rather than re-deriving one from the flattened DTO or the pipeline's cache. */
    @GetMapping("/health/{studentId}")
    public ResponseEntity<ContextHealthReport> health(@PathVariable Long studentId) {
        return decisionContextService.latestContextForStudent(studentId)
                .map(context -> ResponseEntity.ok(healthService.evaluate(context)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Context Observability: everything {@code /metrics} reports plus policy evaluation time,
     * cache hit ratio, snapshot creation time, average context size, health score distribution,
     * and failure count. */
    @GetMapping("/observability")
    public ContextMetricsReport observability() {
        return observabilityService.report();
    }

    @GetMapping("/version")
    public ContextVersion version() {
        return versionService.current();
    }

    /** Recent immutable snapshots, filterable by studentId or sessionId -- matches the
     * audit trail endpoint's existing filtering convention. */
    @GetMapping("/snapshots")
    public List<DecisionContextSnapshot> snapshots(@RequestParam(required = false) Long studentId,
                                                     @RequestParam(required = false) Long sessionId) {
        if (studentId != null) {
            return snapshotService.forStudent(studentId);
        }
        if (sessionId != null) {
            return snapshotService.forSession(sessionId);
        }
        return snapshotService.recent();
    }

    @GetMapping("/snapshots/{snapshotId}")
    public ResponseEntity<DecisionContextSnapshot> snapshot(@PathVariable String snapshotId) {
        return snapshotService.findBySnapshotId(snapshotId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Reads the student/session's latest row written under
     * {@code service.feature.FeatureSchema.SCHEMA_VERSION} specifically -- NOT just "the newest
     * feature_store row for this student/session", since feature_store is also written by
     * {@code adaptation.FeatureStoreUpdater} under a completely different feature_version
     * ("adaptation-v1") and an incompatible 5-key schema (overallSessionPerformance,
     * accuracyValue, ...). Before this filter existed, whichever writer happened to run most
     * recently decided what got sent to ml-engine here -- when the adaptation module wrote after
     * the ML pipeline did, this returned a feature map with none of the 11 keys
     * PredictionValidator actually requires, and every one of them showed up as "missing" even
     * though the real ML feature vector existed one row earlier.
     */
    private Map<String, Double> latestFeatureVector(Long studentId, Long sessionId) {
        List<FeatureStore> rows = sessionId != null
                ? featureStoreRepository.findBySessionIdAndFeatureVersionOrderByCreatedAtAsc(
                        sessionId, FeatureSchema.SCHEMA_VERSION)
                : featureStoreRepository.findByStudentIdAndFeatureVersionOrderByCreatedAtAsc(
                        studentId, FeatureSchema.SCHEMA_VERSION);
        if (rows.isEmpty()) {
            return Map.of();
        }
        FeatureStore latest = rows.get(rows.size() - 1);
        return featureStoreMapper.deserialize(latest.getFeatureVectorJson());
    }
}