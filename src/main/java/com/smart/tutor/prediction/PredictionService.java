package com.smart.tutor.prediction;

import com.smart.tutor.service.feature.FeatureVector;
import org.springframework.stereotype.Service;

/**
 * Prediction Service (Phase 3, Chapter 7).
 *
 * The single entry point anything on the Java side should call for a
 * prediction -- mirrors ml-engine's own PredictionService.py one layer
 * up: cache check -> PredictionClient call -> cache store. Per the
 * chapter brief, "The Decision Engine should call PredictionService
 * instead of directly calling TensorFlow" -- DecisionEngine
 * (service/decision/DecisionEngine.java) doesn't currently call
 * TensorFlow or anything ML-related at all (it's a rule-based engine
 * over session/knowledge-graph state, Phase 1/2 work this chapter
 * deliberately doesn't touch -- see this class's own javadoc note
 * below). This class exists as the loosely-coupled call surface the
 * brief describes, ready for DecisionEngine (or any other future
 * consumer -- a dashboard endpoint, a batch job) to depend on via
 * constructor injection whenever it actually needs a model prediction,
 * without ever importing PredictionClient/TensorFlow concerns
 * directly.
 *
 * Deliberately NOT wired into DecisionEngine.java in this chapter --
 * doing so would mean guessing at which of DecisionEngine's existing
 * rule-based decisions a prediction should influence and how, which is
 * a product/behavior decision this chapter's scope (loose coupling,
 * not behavior change) doesn't cover. "Do NOT modify completed Phase 1
 * or Phase 2 modules unnecessarily" per the chapter brief -- adding an
 * unrequested dependency into DecisionEngine's decision logic would be
 * exactly that.
 */
@Service
public class PredictionService {

    private final PredictionClient predictionClient;
    private final PredictionCache predictionCache;
    private final PredictionMapper predictionMapper;

    public PredictionService(PredictionClient predictionClient, PredictionCache predictionCache,
                              PredictionMapper predictionMapper) {
        this.predictionClient = predictionClient;
        this.predictionCache = predictionCache;
        this.predictionMapper = predictionMapper;
    }

    /** Predicts from an already-extracted FeatureVector (the common
     * case -- see PredictionMapper's javadoc on why FeatureVector,
     * not a bare map, is the primary entry point). */
    public PredictionResponse predict(FeatureVector featureVector, Long sessionId, String modelVersion) {
        PredictionRequest request = predictionMapper.toPredictionRequest(featureVector, sessionId, modelVersion);
        return predictAndCache(request);
    }

    /** Predicts from a bare feature map -- for callers that don't have
     * a FeatureVector on hand (manual/test requests). */
    public PredictionResponse predict(java.util.Map<String, Double> features, Long studentId, Long sessionId,
                                       String modelVersion) {
        PredictionRequest request = predictionMapper.toPredictionRequest(features, studentId, sessionId, modelVersion);
        return predictAndCache(request);
    }

    private PredictionResponse predictAndCache(PredictionRequest request) {
        // "default" as a literal cache-key component when no version is
        // requested -- note this means an explicit "v1" request and an
        // unset-version request that Python would resolve to "v1" get
        // different Java-side cache keys (a missed reuse opportunity,
        // not a correctness issue: each still caches correctly against
        // itself). Resolving "default" to the actual default version
        // here would require this service knowing Python's configured
        // default, which it deliberately doesn't -- see
        // PredictionClient's javadoc on keeping that resolution
        // server-side.
        String version = request.getModelVersion() == null ? "default" : request.getModelVersion();
        String cacheKey = predictionCache.buildKey(version, request.getFeatures());

        PredictionResponse cached = predictionCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        PredictionResponse response = predictionClient.predict(request);
        predictionCache.put(cacheKey, response);
        return response;
    }

    public PredictionCache.CacheStats cacheStats() {
        return predictionCache.stats();
    }
}
