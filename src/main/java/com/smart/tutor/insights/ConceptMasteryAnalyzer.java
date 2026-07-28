package com.smart.tutor.insights;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class ConceptMasteryAnalyzer {

    public List<TopicInsight> analyze(InsightsContext context) {
        Objects.requireNonNull(context, "context");
        return context.conceptMasteries().stream()
                .map(m -> WeakTopicAnalyzer.toTopicInsight(context, m))
                .sorted(Comparator.comparingDouble(TopicInsight::masteryScore).reversed())
                .toList();
    }

    public java.util.Map<TopicInsight.MasteryLevel, Long> distribution(InsightsContext context) {
        List<TopicInsight> all = analyze(context);
        return all.stream().collect(java.util.stream.Collectors.groupingBy(
                TopicInsight::level, java.util.LinkedHashMap::new, java.util.stream.Collectors.counting()));
    }
}
