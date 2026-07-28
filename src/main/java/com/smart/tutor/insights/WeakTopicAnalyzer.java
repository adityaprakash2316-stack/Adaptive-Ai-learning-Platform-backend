package com.smart.tutor.insights;

import com.smart.tutor.model.StudentConceptMastery;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Weak Topic Intelligence (Learning Insights Engine).
 *
 * <p>Ranks a student's practiced concepts by mastery score, ascending, and keeps the ones below
 * the "developing" threshold -- these are the concepts {@link TopicInsight.MasteryLevel#WEAK} or
 * worse where re-teaching/extra practice would have the highest payoff. Only considers concepts
 * the student has actually attempted (attempts &gt; 0); untouched concepts are a curriculum-
 * coverage question, not a weakness, and are surfaced separately by {@link ConceptMasteryAnalyzer}.
 */
@Component
public class WeakTopicAnalyzer {

    private static final double WEAK_THRESHOLD = 0.55;
    private static final int DEFAULT_LIMIT = 5;

    public List<TopicInsight> analyze(InsightsContext context) {
        return analyze(context, DEFAULT_LIMIT);
    }

    public List<TopicInsight> analyze(InsightsContext context, int limit) {
        Objects.requireNonNull(context, "context");
        return context.conceptMasteries().stream()
                .filter(m -> m.getAttempts() != null && m.getAttempts() > 0)
                .filter(m -> m.getMasteryScore() != null && m.getMasteryScore() < WEAK_THRESHOLD)
                .map(m -> toTopicInsight(context, m))
                .sorted(Comparator.comparingDouble(TopicInsight::masteryScore))
                .limit(Math.max(1, limit))
                .toList();
    }

    static TopicInsight toTopicInsight(InsightsContext context, StudentConceptMastery m) {
        String name = context.conceptNamesById().getOrDefault(m.getConceptId(), "Concept #" + m.getConceptId());
        String subject = context.conceptSubjectsById().getOrDefault(m.getConceptId(), "general");
        double score = m.getMasteryScore() == null ? 0.0 : m.getMasteryScore();
        int attempts = m.getAttempts() == null ? 0 : m.getAttempts();
        return new TopicInsight(m.getConceptId(), name, subject, score, attempts, m.getLastPracticed(),
                TopicInsight.MasteryLevel.fromScore(score, attempts));
    }
}
