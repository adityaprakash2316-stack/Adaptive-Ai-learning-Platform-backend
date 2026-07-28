package com.smart.tutor.decisioncontext;

import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.prediction.PredictionResponse;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DecisionContextFactoryTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();

    private PredictionResponse predictionWithDifficulty(double difficulty) {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("req-1");
        prediction.setDifficulty(difficulty);
        prediction.setConfidence(0.75);
        prediction.setMastery(0.5);
        return prediction;
    }

    private StudentLearningProfile profileWithHintUsage(Double averageHintUsage) {
        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setAverageHintUsage(averageHintUsage);
        return profile;
    }

    @Test
    void createWithNullPredictionLeavesDifficultyAndConfidenceAtDefaults() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        DecisionContext context = factory.create(raw);

        assertNull(context.getPrediction());
        assertNull(context.getCurrentDifficulty());
        assertEquals(0.0, context.getPredictionConfidence(), 1e-9);
    }

    @Test
    void bucketsLowDifficultyAsEasy() {
        RawMaterials raw = new RawMaterials(1L, null, null, predictionWithDifficulty(0.1), null,
                null, null, null, null, null, null);
        assertEquals("EASY", factory.create(raw).getCurrentDifficulty());
    }

    @Test
    void bucketsMidDifficultyAsMedium() {
        RawMaterials raw = new RawMaterials(1L, null, null, predictionWithDifficulty(0.5), null,
                null, null, null, null, null, null);
        assertEquals("MEDIUM", factory.create(raw).getCurrentDifficulty());
    }

    @Test
    void bucketsHighDifficultyAsHard() {
        RawMaterials raw = new RawMaterials(1L, null, null, predictionWithDifficulty(0.9), null,
                null, null, null, null, null, null);
        assertEquals("HARD", factory.create(raw).getCurrentDifficulty());
    }

    @Test
    void boundaryDifficultyValuesFallOnExpectedSide() {
        // < 0.34 => EASY, < 0.67 => MEDIUM, else HARD
        assertEquals("EASY", factory.create(rawWithDifficulty(0.33)).getCurrentDifficulty());
        assertEquals("MEDIUM", factory.create(rawWithDifficulty(0.34)).getCurrentDifficulty());
        assertEquals("MEDIUM", factory.create(rawWithDifficulty(0.66)).getCurrentDifficulty());
        assertEquals("HARD", factory.create(rawWithDifficulty(0.67)).getCurrentDifficulty());
    }

    private RawMaterials rawWithDifficulty(double difficulty) {
        return new RawMaterials(1L, null, null, predictionWithDifficulty(difficulty), null,
                null, null, null, null, null, null);
    }

    @Test
    void normalizesHintDependencyIntoZeroToOneRange() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null,
                profileWithHintUsage(1.5), null, null, null, null, null);
        assertEquals(0.5, factory.create(raw).getHintDependency(), 1e-9);
    }

    @Test
    void hintDependencyClampsAtOneWhenUsageExceedsMax() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null,
                profileWithHintUsage(9.0), null, null, null, null, null);
        assertEquals(1.0, factory.create(raw).getHintDependency(), 1e-9);
    }

    @Test
    void hintDependencyIsNullWhenProfileOrUsageMissing() {
        RawMaterials rawNoProfile = new RawMaterials(1L, null, null, null, null,
                null, null, null, null, null, null);
        assertNull(factory.create(rawNoProfile).getHintDependency());

        RawMaterials rawNoUsage = new RawMaterials(1L, null, null, null, null,
                profileWithHintUsage(null), null, null, null, null, null);
        assertNull(factory.create(rawNoUsage).getHintDependency());
    }

    @Test
    void compositeImprovementIndexAveragesMasteryAndConfidenceTrend() {
        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMasteryTrend(0.4);
        profile.setConfidenceTrend(0.8);
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, profile, null, null, null, null, null);
        assertEquals(0.6, factory.create(raw).getImprovementIndex(), 1e-9);
    }

    @Test
    void compositeImprovementIndexUsesWhicheverSingleTrendIsPresent() {
        StudentLearningProfile onlyMastery = new StudentLearningProfile();
        onlyMastery.setMasteryTrend(0.4);
        RawMaterials rawMastery = new RawMaterials(1L, null, null, null, null, onlyMastery, null, null, null, null, null);
        assertEquals(0.4, factory.create(rawMastery).getImprovementIndex(), 1e-9);

        StudentLearningProfile neither = new StudentLearningProfile();
        RawMaterials rawNeither = new RawMaterials(1L, null, null, null, null, neither, null, null, null, null, null);
        assertNull(factory.create(rawNeither).getImprovementIndex());
    }

    @Test
    void copiesStudentIdAndFeatureSummaryThrough() {
        Map<String, Double> features = Map.of("hintUsage", 0.3);
        RawMaterials raw = new RawMaterials(42L, null, null, null, null, null, null, null, null, features, null);
        DecisionContext context = factory.create(raw);

        assertEquals(42L, context.getStudentId());
        assertEquals(features, context.getFeatureSummary());
        assertNotNull(context.getMetadata());
        assertEquals(42L, context.getMetadata().getStudentId());
        assertFalse(context.getMetadata().isCacheHit());
    }
}
