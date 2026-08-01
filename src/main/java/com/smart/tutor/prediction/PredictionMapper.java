package com.smart.tutor.prediction;

import com.smart.tutor.service.feature.FeatureVector;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Prediction Mapper (Phase 3, Chapter 7).
 *
 * Translation only, same Mapper Pattern role as mapper/FeatureStoreMapper
 * and mapper/BehaviorMapper -- PredictionService/PredictionController
 * never build a PredictionRequest or read a PredictionResponse's fields
 * by hand.
 *
 * toPredictionRequest() takes a FeatureVector (service/feature's
 * output, already normalized 0-1 -- see FeatureVector.java's own
 * javadoc) as its primary input rather than a bare
 * Map&lt;String, Double&gt;, so the one place this codebase already
 * produces a validated, correctly-keyed feature map is also the one
 * place a PredictionRequest gets built from -- a caller can't
 * accidentally send an unnormalized or hand-built map to the ml-engine
 * through this mapper.
 *
 * Both overloads route through {@link #withDerivedFeatures(Map)} before
 * building the request. The trained model was fit on
 * config/feature_schema.py's 11 raw features PLUS 3 features that
 * ml-engine's feature_engineering/FeatureTransformer.py derives at
 * training time (struggleScore, confidenceGap, effortEfficiency) --
 * see that class's own docstring for why each one exists. Nothing on
 * the Java side ever computed those 3, so every prediction request
 * left this mapper 3 features short of what
 * PredictionValidator.validate_request() actually requires, and
 * ml-engine rejected every request with "Missing required feature(s)"
 * regardless of what data existed for the student/session. Deriving
 * them here, with the exact same formulas FeatureTransformer.py uses,
 * keeps the two sides in sync without duplicating training-vs-inference
 * feature logic in two unrelated places long-term (see the note below
 * on why this mirrors rather than calls the Python code).
 */
@Component
public class PredictionMapper {

    // Mirrors feature_engineering/FeatureTransformer.py's _EPSILON --
    // avoids a divide-by-zero in effortEfficiency when timeSpentSeconds
    // normalizes to exactly 0.
    private static final double EPSILON = 1e-6;

    public PredictionRequest toPredictionRequest(FeatureVector featureVector, Long sessionId, String modelVersion) {
        return new PredictionRequest(withDerivedFeatures(featureVector.features()), featureVector.studentId(),
                sessionId, modelVersion);
    }

    /** Overload for callers that don't have a full FeatureVector on
     * hand (e.g. a one-off manual prediction request from a
     * controller/test) -- still routes through this one mapper rather
     * than letting callers construct PredictionRequest directly. */
    public PredictionRequest toPredictionRequest(Map<String, Double> features, Long studentId, Long sessionId,
                                                  String modelVersion) {
        return new PredictionRequest(withDerivedFeatures(features), studentId, sessionId, modelVersion);
    }

    /**
     * Adds struggleScore/confidenceGap/effortEfficiency on top of the
     * given raw feature map, exactly matching
     * FeatureTransformer.transform()'s three formulas and its
     * "only add a derived feature if its inputs are present" guard
     * (so a caller sending a partial/manual feature map for testing
     * doesn't get a derived feature silently computed from missing
     * inputs -- it'll surface as a normal "missing required feature"
     * from ml-engine instead, same as any other missing raw feature).
     *
     * This intentionally reimplements the formulas rather than calling
     * into ml-engine to compute them, matching how this project already
     * keeps config/feature_schema.py and its Python mirror in sync by
     * hand (see that file's own docstring) -- there's no cross-language
     * call path from Java to a single Python source of truth here. If
     * FeatureTransformer.py's formulas change, this method needs the
     * same change in the same commit.
     */
    private Map<String, Double> withDerivedFeatures(Map<String, Double> rawFeatures) {
        if (rawFeatures == null) {
            return rawFeatures;
        }
        Map<String, Double> out = new LinkedHashMap<>(rawFeatures);

        Double attemptCount = out.get("attemptCount");
        Double hintLevel = out.get("hintLevel");
        if (attemptCount != null && hintLevel != null) {
            out.put("struggleScore", (attemptCount + hintLevel) / 2.0);
        }

        Double confidenceScore = out.get("confidenceScore");
        Double verificationScore = out.get("verificationScore");
        if (confidenceScore != null && verificationScore != null) {
            out.put("confidenceGap", confidenceScore - verificationScore);
        }

        Double quizScore = out.get("quizScore");
        Double timeSpentSeconds = out.get("timeSpentSeconds");
        if (quizScore != null && timeSpentSeconds != null) {
            out.put("effortEfficiency", quizScore / (timeSpentSeconds + EPSILON));
        }

        return out;
    }

    /** Flattens a PredictionResponse into the plain map shape
     * PredictionController returns -- kept here rather than relying on
     * Jackson's default serialization of PredictionResponse directly,
     * so the Java API's response shape can diverge from the Python
     * wire format later (e.g. renaming a field for a Java-side
     * consumer) without that being a breaking change to
     * PredictionClient's own deserialization contract. */
    public Map<String, Object> toResponseMap(PredictionResponse response) {
        return Map.ofEntries(
                Map.entry("requestId", response.getRequestId()),
                Map.entry("studentId", response.getStudentId() == null ? "" : response.getStudentId()),
                Map.entry("modelVersion", response.getModelVersion()),
                Map.entry("mastery", response.getMastery()),
                Map.entry("confidence", response.getConfidence()),
                Map.entry("confusion", response.getConfusion()),
                Map.entry("difficulty", response.getDifficulty()),
                Map.entry("nextConceptIndex", response.getNextConcept().getIndex()),
                Map.entry("nextConceptProbability", response.getNextConcept().getProbability()),
                Map.entry("hintLevel", response.getHintLevel()),
                Map.entry("dropoutRisk", response.getDropoutRisk()),
                Map.entry("learningVelocity", response.getLearningVelocity()),
                Map.entry("fromCache", response.isFromCache())
        );
    }
}