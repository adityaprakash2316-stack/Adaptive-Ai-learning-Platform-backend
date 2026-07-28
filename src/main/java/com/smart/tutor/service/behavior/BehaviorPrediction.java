package com.smart.tutor.service.behavior;

/**
 * Result of a BehaviorAnalyzer.predict() call. "Confidence" here is the
 * rule engine's own confidence in its label (how cleanly the features
 * matched a rule), not an AI-model confidence -- consistent with the rest
 * of this module: everything is rule-based, nothing is inference.
 */
public class BehaviorPrediction {

    private final BehaviorLabel label;
    private final double confidence;
    private final String recommendedAction;

    public BehaviorPrediction(BehaviorLabel label, double confidence, String recommendedAction) {
        this.label = label;
        this.confidence = confidence;
        this.recommendedAction = recommendedAction;
    }

    public BehaviorLabel getLabel() { return label; }
    public double getConfidence() { return confidence; }
    public String getRecommendedAction() { return recommendedAction; }
}
