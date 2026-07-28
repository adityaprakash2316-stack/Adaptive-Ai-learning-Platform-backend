package com.smart.tutor.recommendation;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class RecommendationAnalyzer {

    private final TopicRecommendationGenerator topicGenerator;
    private final PracticeRecommendationGenerator practiceGenerator;
    private final RevisionRecommendationGenerator revisionGenerator;
    private final ResourceRecommendationGenerator resourceGenerator;

    public RecommendationAnalyzer(TopicRecommendationGenerator topicGenerator,
                                   PracticeRecommendationGenerator practiceGenerator,
                                   RevisionRecommendationGenerator revisionGenerator,
                                   ResourceRecommendationGenerator resourceGenerator) {
        this.topicGenerator = topicGenerator;
        this.practiceGenerator = practiceGenerator;
        this.revisionGenerator = revisionGenerator;
        this.resourceGenerator = resourceGenerator;
    }

    public RecommendationProfile analyze(RecommendationContext context) {
        Objects.requireNonNull(context, "context");

        TopicRecommendationGenerator.Result topics = topicGenerator.generate(context);
        PracticeRecommendationGenerator.Result practice = practiceGenerator.generate(context);
        RevisionRecommendationGenerator.Result revision = revisionGenerator.generate(context);
        ResourceRecommendationGenerator.Result resources = resourceGenerator.generate(context);

        RecommendationScore overallScore = deriveOverallScore(topics, practice, revision, resources);
        RecommendationConfidence overallConfidence = deriveOverallConfidence(topics, practice, revision, resources);
        List<RecommendationReason> reasons = buildReasons(topics, practice, revision, resources);

        return new RecommendationProfile(topics, practice, revision, resources, overallScore, overallConfidence,
                reasons);
    }

    private RecommendationScore deriveOverallScore(TopicRecommendationGenerator.Result topics,
                                                     PracticeRecommendationGenerator.Result practice,
                                                     RevisionRecommendationGenerator.Result revision,
                                                     ResourceRecommendationGenerator.Result resources) {
        List<Double> scores = new ArrayList<>();
        topics.items().forEach(item -> scores.add(item.score().value()));
        practice.items().forEach(item -> scores.add(item.score().value()));
        revision.items().forEach(item -> scores.add(item.score().value()));
        resources.items().forEach(item -> scores.add(item.score().value()));
        double average = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return RecommendationScore.of(average);
    }

    private RecommendationConfidence deriveOverallConfidence(TopicRecommendationGenerator.Result topics,
                                                               PracticeRecommendationGenerator.Result practice,
                                                               RevisionRecommendationGenerator.Result revision,
                                                               ResourceRecommendationGenerator.Result resources) {
        double average = List.of(topics.confidence().value(), practice.confidence().value(),
                        revision.confidence().value(), resources.confidence().value())
                .stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return RecommendationConfidence.of(average);
    }

    private List<RecommendationReason> buildReasons(TopicRecommendationGenerator.Result topics,
                                                      PracticeRecommendationGenerator.Result practice,
                                                      RevisionRecommendationGenerator.Result revision,
                                                      ResourceRecommendationGenerator.Result resources) {
        List<RecommendationReason> reasons = new ArrayList<>();
        topics.items().forEach(item -> reasons.add(RecommendationReason.of(RecommendationCategory.TOPIC,
                item.type().name(), item.reason())));
        practice.items().forEach(item -> reasons.add(RecommendationReason.of(RecommendationCategory.PRACTICE,
                item.type().name(), item.reason())));
        revision.items().forEach(item -> reasons.add(RecommendationReason.of(RecommendationCategory.REVISION,
                item.type().name(), item.reason())));
        resources.items().forEach(item -> reasons.add(RecommendationReason.of(RecommendationCategory.RESOURCE,
                item.type().name(), item.reason())));
        return reasons;
    }
}
