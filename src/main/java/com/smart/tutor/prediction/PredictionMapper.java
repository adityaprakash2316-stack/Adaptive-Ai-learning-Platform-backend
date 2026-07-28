package com.smart.tutor.prediction;

import com.smart.tutor.service.feature.FeatureVector;
import org.springframework.stereotype.Component;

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
 */
@Component
public class PredictionMapper {

    public PredictionRequest toPredictionRequest(FeatureVector featureVector, Long sessionId, String modelVersion) {
        return new PredictionRequest(featureVector.features(), featureVector.studentId(), sessionId, modelVersion);
    }

    /** Overload for callers that don't have a full FeatureVector on
     * hand (e.g. a one-off manual prediction request from a
     * controller/test) -- still routes through this one mapper rather
     * than letting callers construct PredictionRequest directly. */
    public PredictionRequest toPredictionRequest(Map<String, Double> features, Long studentId, Long sessionId,
                                                  String modelVersion) {
        return new PredictionRequest(features, studentId, sessionId, modelVersion);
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
