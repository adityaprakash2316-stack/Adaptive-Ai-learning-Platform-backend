package com.smart.tutor.insights;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Strong Topic Intelligence (Learning Insights Engine).
 *
 * <p>Mirrors {@link WeakTopicAnalyzer} at the other end of the scale: concepts at {@link
 * TopicInsight.MasteryLevel#PROFICIENT} or {@link TopicInsight.MasteryLevel#MASTERED}, ranked
 * descending by score. Used both to praise/reinforce in the personalized report and as the
 * "can be used to explain to peers / build on next" signal for {@code RecommendationService}
 * integration.
 */
@Component
public class StrongTopicAnalyzer {

    private static final double STRONG_THRESHOLD = 0.75;
    private static final int DEFAULT_LIMIT = 5;

    public List<TopicInsight> analyze(InsightsContext context) {
        return analyze(context, DEFAULT_LIMIT);
    }

    public List<TopicInsight> analyze(InsightsContext context, int limit) {
        Objects.requireNonNull(context, "context");
        return context.conceptMasteries().stream()
                .filter(m -> m.getAttempts() != null && m.getAttempts() > 0)
                .filter(m -> m.getMasteryScore() != null && m.getMasteryScore() >= STRONG_THRESHOLD)
                .map(m -> WeakTopicAnalyzer.toTopicInsight(context, m))
                .sorted(Comparator.comparingDouble(TopicInsight::masteryScore).reversed())
                .limit(Math.max(1, limit))
                .toList();
    }
}
