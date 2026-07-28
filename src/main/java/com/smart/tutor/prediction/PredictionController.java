package com.smart.tutor.prediction;

import com.smart.tutor.mapper.FeatureStoreMapper;
import com.smart.tutor.model.FeatureStore;
import com.smart.tutor.repository.FeatureStoreRepository;
import com.smart.tutor.service.feature.FeatureSchema;
import com.smart.tutor.service.feature.FeatureVector;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Prediction Controller (Phase 3, Chapter 7).
 *
 * No business logic here -- same rule every controller in this
 * codebase follows (see controller/FeatureController.java's own
 * javadoc). Exposes PredictionService to whatever calls this backend
 * (a dashboard, a manual test) without that caller needing to know
 * the ml-engine's URL/contract exists at all -- it talks to this
 * controller, which talks to PredictionService, which talks to
 * PredictionClient.
 */
@RestController
@RequestMapping("/api/predictions")
@CrossOrigin(origins = "*")
public class PredictionController {

    private final PredictionService predictionService;
    private final PredictionMapper predictionMapper;
    private final FeatureStoreRepository featureStoreRepository;
    private final FeatureStoreMapper featureStoreMapper;

    public PredictionController(PredictionService predictionService, PredictionMapper predictionMapper,
                                 FeatureStoreRepository featureStoreRepository, FeatureStoreMapper featureStoreMapper) {
        this.predictionService = predictionService;
        this.predictionMapper = predictionMapper;
        this.featureStoreRepository = featureStoreRepository;
        this.featureStoreMapper = featureStoreMapper;
    }

    /** Predicts from a raw feature map supplied directly in the
     * request body -- mainly for manual testing/debugging without
     * needing an existing StudentBehavior row. */
    @PostMapping("/predict")
    public Map<String, Object> predict(@RequestBody PredictionRequest request) {
        PredictionResponse response = predictionService.predict(
                request.getFeatures(), request.getStudentId(), request.getSessionId(), request.getModelVersion());
        return predictionMapper.toResponseMap(response);
    }

    /** Predicts from an existing, already-extracted FeatureStore row --
     * the realistic path once Chapter 7 is actually wired into the
     * rest of the app (e.g. by a future DecisionEngine consumer): reads
     * the persisted feature vector rather than requiring the caller to
     * re-supply raw features. Looks up by (behaviorId, current
     * FeatureSchema.SCHEMA_VERSION), same key
     * FeatureStoreService.save() itself writes under. */
    @PostMapping("/predict/behavior/{behaviorId}")
    public ResponseEntity<Map<String, Object>> predictForBehavior(@PathVariable Long behaviorId,
                                                                    @RequestParam(required = false) String modelVersion) {
        return featureStoreRepository.findFirstByBehaviorIdAndFeatureVersion(behaviorId, FeatureSchema.SCHEMA_VERSION)
                .map(this::toFeatureVector)
                .map(featureVector -> predictionService.predict(featureVector, null, modelVersion))
                .map(predictionMapper::toResponseMap)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private FeatureVector toFeatureVector(FeatureStore entity) {
        Map<String, Double> features = featureStoreMapper.deserialize(entity.getFeatureVectorJson());
        double quality = entity.getQualityScore() == null ? 1.0 : entity.getQualityScore();
        return new FeatureVector(entity.getStudentId(), entity.getBehaviorId(), features, quality);
    }

    @GetMapping("/cache/stats")
    public PredictionCache.CacheStats cacheStats() {
        return predictionService.cacheStats();
    }
}
