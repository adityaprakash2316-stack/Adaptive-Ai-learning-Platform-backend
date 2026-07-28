package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class KnowledgeGapAnalyzer {

    private static final int REPEATED_MISTAKE_THRESHOLD = 2;

    private final PrerequisiteAnalyzer prerequisiteAnalyzer;
    private final ConceptDependencyAnalyzer dependencyAnalyzer;
    private final MasteryGapAnalyzer masteryGapAnalyzer;
    private final WeakConceptAnalyzer weakConceptAnalyzer;
    private final ConceptRelationshipAnalyzer relationshipAnalyzer;

    public KnowledgeGapAnalyzer(PrerequisiteAnalyzer prerequisiteAnalyzer,
                                 ConceptDependencyAnalyzer dependencyAnalyzer,
                                 MasteryGapAnalyzer masteryGapAnalyzer,
                                 WeakConceptAnalyzer weakConceptAnalyzer,
                                 ConceptRelationshipAnalyzer relationshipAnalyzer) {
        this.prerequisiteAnalyzer = prerequisiteAnalyzer;
        this.dependencyAnalyzer = dependencyAnalyzer;
        this.masteryGapAnalyzer = masteryGapAnalyzer;
        this.weakConceptAnalyzer = weakConceptAnalyzer;
        this.relationshipAnalyzer = relationshipAnalyzer;
    }

    public KnowledgeGapProfile analyze(KnowledgeGapContext context) {
        Objects.requireNonNull(context, "context");

        PrerequisiteAnalyzer.Result prerequisiteResult = prerequisiteAnalyzer.analyze(context);
        ConceptDependencyAnalyzer.Result dependencyResult = dependencyAnalyzer.analyze(context);
        MasteryGapAnalyzer.Result masteryResult = masteryGapAnalyzer.analyze(context);
        WeakConceptAnalyzer.Result weakConceptResult = weakConceptAnalyzer.analyze(context);
        ConceptRelationshipAnalyzer.Result relationshipResult = relationshipAnalyzer.analyze(context);

        List<KnowledgeGap> revisionNeeds = detectRevisionNeeds(context);

        KnowledgeGapScore overallSeverity = deriveOverallSeverity(prerequisiteResult, masteryResult,
                weakConceptResult, relationshipResult, revisionNeeds);
        KnowledgeGapConfidence overallConfidence = deriveOverallConfidence(prerequisiteResult, dependencyResult,
                masteryResult, weakConceptResult, relationshipResult);
        List<KnowledgeGapReason> reasons = buildReasons(prerequisiteResult, dependencyResult, masteryResult,
                weakConceptResult, relationshipResult, revisionNeeds);

        return new KnowledgeGapProfile(
                relationshipResult.missingConcepts(),
                weakConceptResult.items(),
                prerequisiteResult.items(),
                masteryResult.items(),
                relationshipResult.forgottenConcepts(),
                revisionNeeds,
                dependencyResult.items(),
                overallSeverity,
                overallConfidence,
                reasons);
    }

    private List<KnowledgeGap> detectRevisionNeeds(KnowledgeGapContext context) {
        List<KnowledgeGap> gaps = new ArrayList<>();

        Map<String, Long> mistakesByLesson = context.interactions().stream()
                .filter(interaction -> !"CORRECT".equalsIgnoreCase(interaction.correctness()))
                .collect(Collectors.groupingBy(KnowledgeGapContext.InteractionSnapshot::lessonType,
                        Collectors.counting()));

        mistakesByLesson.forEach((lessonType, count) -> {
            if (count >= REPEATED_MISTAKE_THRESHOLD) {
                double severityValue = Math.min(1.0, 0.4 + count * 0.1);
                gaps.add(KnowledgeGap.of(KnowledgeGap.Type.REPEATED_MISTAKE, lessonType, null,
                        KnowledgeGapScore.of(severityValue), KnowledgeGapConfidence.of(0.6),
                        "Recorded " + count + " incorrect attempts on " + lessonType + "."));
            }
        });

        if (context.analyticsMasteryBand().name().equals("LOW")
                && !context.recommendationWeakTopics().isEmpty()) {
            for (String topic : context.recommendationWeakTopics()) {
                gaps.add(KnowledgeGap.of(KnowledgeGap.Type.REVISION_NEEDED, topic, null,
                        KnowledgeGapScore.of(0.6), KnowledgeGapConfidence.of(0.55),
                        "Low overall mastery band combined with a flagged revision topic."));
            }
        }

        return gaps;
    }

    private KnowledgeGapScore deriveOverallSeverity(PrerequisiteAnalyzer.Result prerequisiteResult,
                                                      MasteryGapAnalyzer.Result masteryResult,
                                                      WeakConceptAnalyzer.Result weakConceptResult,
                                                      ConceptRelationshipAnalyzer.Result relationshipResult,
                                                      List<KnowledgeGap> revisionNeeds) {
        List<Double> severities = new ArrayList<>();
        prerequisiteResult.items().forEach(gap -> severities.add(gap.severity().value()));
        masteryResult.items().forEach(gap -> severities.add(gap.severity().value()));
        weakConceptResult.items().forEach(gap -> severities.add(gap.severity().value()));
        relationshipResult.missingConcepts().forEach(gap -> severities.add(gap.severity().value()));
        relationshipResult.forgottenConcepts().forEach(gap -> severities.add(gap.severity().value()));
        revisionNeeds.forEach(gap -> severities.add(gap.severity().value()));
        double average = severities.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return KnowledgeGapScore.of(average);
    }

    private KnowledgeGapConfidence deriveOverallConfidence(PrerequisiteAnalyzer.Result prerequisiteResult,
                                                              ConceptDependencyAnalyzer.Result dependencyResult,
                                                              MasteryGapAnalyzer.Result masteryResult,
                                                              WeakConceptAnalyzer.Result weakConceptResult,
                                                              ConceptRelationshipAnalyzer.Result relationshipResult) {
        double average = List.of(prerequisiteResult.confidence().value(), dependencyResult.confidence().value(),
                        masteryResult.confidence().value(), weakConceptResult.confidence().value(),
                        relationshipResult.confidence().value())
                .stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return KnowledgeGapConfidence.of(average);
    }

    private List<KnowledgeGapReason> buildReasons(PrerequisiteAnalyzer.Result prerequisiteResult,
                                                    ConceptDependencyAnalyzer.Result dependencyResult,
                                                    MasteryGapAnalyzer.Result masteryResult,
                                                    WeakConceptAnalyzer.Result weakConceptResult,
                                                    ConceptRelationshipAnalyzer.Result relationshipResult,
                                                    List<KnowledgeGap> revisionNeeds) {
        List<KnowledgeGapReason> reasons = new ArrayList<>();
        prerequisiteResult.items().forEach(gap -> reasons.add(KnowledgeGapReason.of(
                KnowledgeGapCategory.PREREQUISITE, gap.type().name(), gap.reason())));
        dependencyResult.items().forEach(finding -> reasons.add(KnowledgeGapReason.of(
                KnowledgeGapCategory.DEPENDENCY, "DEPENDENCY_FAILURE",
                finding.conceptName() + " has an unmastered dependency chain of "
                        + finding.unmasteredDependencyChain().size() + " concept(s).")));
        masteryResult.items().forEach(gap -> reasons.add(KnowledgeGapReason.of(
                KnowledgeGapCategory.MASTERY, gap.type().name(), gap.reason())));
        weakConceptResult.items().forEach(gap -> reasons.add(KnowledgeGapReason.of(
                KnowledgeGapCategory.WEAK, gap.type().name(), gap.reason())));
        relationshipResult.missingConcepts().forEach(gap -> reasons.add(KnowledgeGapReason.of(
                KnowledgeGapCategory.MISSING, gap.type().name(), gap.reason())));
        relationshipResult.forgottenConcepts().forEach(gap -> reasons.add(KnowledgeGapReason.of(
                KnowledgeGapCategory.FORGOTTEN, gap.type().name(), gap.reason())));
        revisionNeeds.forEach(gap -> reasons.add(KnowledgeGapReason.of(
                gap.type() == KnowledgeGap.Type.REPEATED_MISTAKE
                        ? KnowledgeGapCategory.REPEATED_MISTAKE : KnowledgeGapCategory.REVISION,
                gap.type().name(), gap.reason())));
        return reasons;
    }
}
