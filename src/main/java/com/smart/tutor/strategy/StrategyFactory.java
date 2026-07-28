package com.smart.tutor.strategy;

import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Strategy Factory (Chapter 9D -- Strategy Selection Engine).
 *
 * The only supported way to build a {@link StrategyResult} -- same
 * Factory Pattern role {@code LearningDiagnosisFactory} plays in
 * Chapter 9C. Takes the {@link StrategyContext} {@link
 * StrategySelectionEngine} already extracted plus the {@link
 * StrategyRanking} {@link StrategySelector} already computed, and
 * assembles {@link StrategyConfidence}, {@link StrategySummary}, and
 * {@link StrategyExplanation} around them. Contains no ranking or
 * scoring logic of its own -- every score and rationale it uses was
 * already produced by {@link StrategyAnalyzer}/{@link StrategySelector}.
 */
@Component
public class StrategyFactory {

    public StrategyResult build(StrategyContext context, StrategyRanking ranking) {
        StrategyEvaluation selected = ranking.selected();
        StrategyConfidence confidence = buildConfidence(context, ranking);
        StrategySummary summary = buildSummary(context, ranking);
        StrategyExplanation explanation = buildExplanation(context, ranking, confidence);

        List<StrategyType> alternatives = ranking.alternatives().stream()
                .map(StrategyEvaluation::strategyType)
                .toList();

        return new StrategyResult(
                UUID.randomUUID().toString(),
                context.studentId(),
                context.sessionId(),
                context.diagnosisId(),
                confidence,
                selected.strategyType(),
                selected.score().overall(),
                selected.rationale(),
                alternatives,
                summary,
                explanation,
                ranking,
                LocalDateTime.now());
    }

    /** diagnosisReliability: passed straight through from the source diagnosis's own
     * confidence, since this chapter has no independent way to verify a diagnosis it never
     * re-computes. rankingMargin: how clearly the winning strategy beat its closest
     * alternative -- see {@link StrategyRanking#topMargin()}. overall blends the two so a
     * close race between candidates pulls confidence down even when the source diagnosis was
     * itself highly reliable. */
    private StrategyConfidence buildConfidence(StrategyContext context, StrategyRanking ranking) {
        double diagnosisReliability = clampUnit(context.diagnosisConfidenceOverall());
        double rankingMargin = clampUnit(ranking.topMargin());
        double overall = 0.6 * diagnosisReliability + 0.4 * rankingMargin;
        return new StrategyConfidence(round(overall), round(diagnosisReliability), round(rankingMargin));
    }

    private StrategySummary buildSummary(StrategyContext context, StrategyRanking ranking) {
        StrategyEvaluation selected = ranking.selected();
        String headline = "Student " + context.studentId() + "'s recommended teaching strategy is "
                + describe(selected.strategyType()) + " (score " + selected.score().overall() + ").";

        List<String> highlights = new ArrayList<>();
        highlights.add(selected.rationale());
        for (StrategyEvaluation alternative : ranking.alternatives().stream().limit(3).toList()) {
            highlights.add("Alternative: " + describe(alternative.strategyType())
                    + " (score " + alternative.score().overall() + ") -- " + alternative.rationale());
        }

        return StrategySummary.of(headline, highlights);
    }

    private StrategyExplanation buildExplanation(StrategyContext context, StrategyRanking ranking, StrategyConfidence confidence) {
        List<DecisionReason> findings = new ArrayList<>();

        findings.add(DecisionReason.info("STRATEGY_SELECTED",
                "Selected strategy: " + ranking.selected().strategyType() + "."));

        if (!context.diagnosisReliable()) {
            findings.add(DecisionReason.warning("STRATEGY_UNRELIABLE_DIAGNOSIS",
                    "Source LearningDiagnosisResult was not marked reliable -- this selection inherits that uncertainty."));
        }
        if (ranking.ranked().size() == 1) {
            findings.add(DecisionReason.info("STRATEGY_SINGLE_CANDIDATE",
                    "Only one candidate strategy was evaluated -- no alternatives were available to compare against."));
        } else if (ranking.topMargin() < 0.05) {
            findings.add(DecisionReason.warning("STRATEGY_CLOSE_RANKING",
                    "Top-ranked strategy beat the runner-up by only " + round(ranking.topMargin())
                            + " -- consider this selection provisional."));
        }
        if (!confidence.isReliable()) {
            findings.add(DecisionReason.warning("STRATEGY_LOW_CONFIDENCE",
                    "Overall strategy confidence " + confidence.overall() + " is below the reliable threshold "
                            + StrategyConfidence.RELIABLE_THRESHOLD + "."));
        }

        return StrategyExplanation.of(findings);
    }

    private String describe(StrategyType type) {
        return type.name().replace('_', ' ').toLowerCase();
    }

    private double clampUnit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
