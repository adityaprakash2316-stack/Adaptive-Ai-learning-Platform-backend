package com.smart.tutor.diagnosis;

import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Learning Diagnosis Factory (Chapter 9C -- Learning Diagnosis Engine).
 *
 * The only supported way to build a {@link LearningDiagnosisResult} --
 * same Factory Pattern role {@code ReasoningFactory} plays for {@code
 * ReasoningResult} in Chapter 9B. Takes the {@link
 * LearningDiagnosisContext} {@link LearningDiagnosisEngine} already
 * extracted plus the {@link LearningDiagnosisProfile} {@link
 * LearningDiagnosisAnalyzer} already computed, and assembles {@link
 * LearningDiagnosisConfidence}, {@link LearningDiagnosisSummary}, and
 * {@link LearningDiagnosisExplanation} around them. Contains no
 * classification logic of its own beyond confidence/summary/explanation
 * rendering -- every classification it uses was already produced by
 * LearningDiagnosisAnalyzer.
 */
@Component
public class LearningDiagnosisFactory {

    public LearningDiagnosisResult build(LearningDiagnosisContext dc, LearningDiagnosisProfile profile) {
        LearningDiagnosisConfidence confidence = buildConfidence(dc, profile);
        LearningDiagnosisSummary summary = buildSummary(dc, profile);
        LearningDiagnosisExplanation explanation = buildExplanation(dc, profile);

        return new LearningDiagnosisResult(
                UUID.randomUUID().toString(),
                dc.studentId(),
                dc.sessionId(),
                dc.reasoningId(),
                confidence,
                profile.learningStyle(),
                profile.knowledgeReadiness(),
                profile.learningFoundation(),
                profile.retentionStatus(),
                profile.reasoningAbility(),
                profile.learningStability(),
                profile.learningMomentum(),
                profile.motivationLevel(),
                profile.cognitiveLoad(),
                summary,
                explanation,
                profile,
                LocalDateTime.now());
    }

    /** sourceReliability: passed straight through from the Reasoning Engine's own confidence,
     * since this chapter has no independent way to verify a ReasoningResult it never
     * re-computes. classificationConsistency: how closely the momentum-based reading agrees
     * with the stability-based reading -- large disagreement between "is this student
     * trending up" and "is this student's behavior stable" is itself a reason to trust the
     * overall diagnosis less, the same signalConsistency idea ReasoningFactory applies one
     * layer down. */
    private LearningDiagnosisConfidence buildConfidence(LearningDiagnosisContext dc, LearningDiagnosisProfile profile) {
        double sourceReliability = clampUnit(dc.reasoningConfidenceOverall());
        double classificationConsistency = 1.0 - Math.abs(ordinalPosition(profile.learningMomentum())
                - ordinalPosition(profile.learningStability()));
        double overall = 0.6 * sourceReliability + 0.4 * classificationConsistency;
        return new LearningDiagnosisConfidence(round(overall), round(sourceReliability), round(classificationConsistency));
    }

    private LearningDiagnosisSummary buildSummary(LearningDiagnosisContext dc, LearningDiagnosisProfile profile) {
        String headline = "Student " + dc.studentId() + " shows a " + describeFoundation(profile.learningFoundation())
                + " learning foundation with " + describeMomentum(profile.learningMomentum()) + " momentum.";

        List<String> highlights = new ArrayList<>();
        highlights.add("Learning style: " + profile.learningStyle() + ".");
        highlights.add("Knowledge readiness: " + profile.knowledgeReadiness() + ".");
        highlights.add("Retention: " + profile.retentionStatus() + ".");
        highlights.add("Reasoning ability: " + profile.reasoningAbility() + ".");
        highlights.add("Motivation: " + profile.motivationLevel() + ".");
        highlights.add("Cognitive load: " + profile.cognitiveLoad() + ".");

        return LearningDiagnosisSummary.of(headline, highlights);
    }

    private LearningDiagnosisExplanation buildExplanation(LearningDiagnosisContext dc, LearningDiagnosisProfile profile) {
        List<DecisionReason> findings = new ArrayList<>();

        findings.add(DecisionReason.info("DIAGNOSIS_FOUNDATION",
                "Learning foundation assessed as " + profile.learningFoundation() + "."));

        if (!dc.reasoningReliable()) {
            findings.add(DecisionReason.warning("DIAGNOSIS_UNRELIABLE_SOURCE",
                    "Source ReasoningResult was not marked reliable -- this diagnosis inherits that uncertainty."));
        }
        if (profile.retentionStatus() == LearningDiagnosisProfile.RetentionStatus.AVERAGE
                && dc.memoryUtilization() == 0.0) {
            findings.add(DecisionReason.warning("DIAGNOSIS_RETENTION_DEFAULTED",
                    "No memory context was available upstream -- retention defaulted to AVERAGE rather than reading as POOR."));
        }
        findings.add(DecisionReason.info("DIAGNOSIS_MOTIVATION_HEURISTIC",
                "Motivation is inferred from learning momentum and attention quality; no direct motivation signal exists upstream yet."));
        findings.add(DecisionReason.info("DIAGNOSIS_LEARNING_STYLE_HEURISTIC",
                "Learning style is inferred from attention quality, cognitive load, and concept-vs-knowledge readiness; no interaction-channel telemetry exists upstream yet."));
        if (profile.cognitiveLoad() == LearningDiagnosisProfile.CognitiveLoadLevel.HIGH) {
            findings.add(DecisionReason.warning("DIAGNOSIS_HIGH_COGNITIVE_LOAD",
                    "Current cognitive load reads as HIGH."));
        }
        if (profile.learningFoundation() == LearningDiagnosisProfile.LearningFoundation.WEAK
                && profile.learningMomentum() == LearningDiagnosisProfile.LearningMomentumLevel.DECLINING) {
            findings.add(DecisionReason.critical("DIAGNOSIS_WEAK_FOUNDATION_DECLINING",
                    "Weak learning foundation combined with declining momentum indicates the student's learning condition needs attention."));
        }

        return LearningDiagnosisExplanation.of(findings);
    }

    private String describeFoundation(LearningDiagnosisProfile.LearningFoundation foundation) {
        return switch (foundation) {
            case WEAK -> "weak";
            case MODERATE -> "moderate";
            case STRONG -> "strong";
        };
    }

    private String describeMomentum(LearningDiagnosisProfile.LearningMomentumLevel momentum) {
        return switch (momentum) {
            case DECLINING -> "declining";
            case STABLE -> "stable";
            case IMPROVING -> "improving";
        };
    }

    /** Maps a three-value enum's ordinal (0/1/2) onto the same 0.0-1.0 scale
     * classificationConsistency compares across two different enum types. */
    private double ordinalPosition(Enum<?> value) {
        return value.ordinal() / 2.0;
    }

    private double clampUnit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
