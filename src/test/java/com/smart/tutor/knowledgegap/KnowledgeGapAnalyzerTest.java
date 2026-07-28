package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeGapAnalyzerTest {

    @Mock
    private PrerequisiteAnalyzer prerequisiteAnalyzer;

    @Mock
    private ConceptDependencyAnalyzer dependencyAnalyzer;

    @Mock
    private MasteryGapAnalyzer masteryGapAnalyzer;

    @Mock
    private WeakConceptAnalyzer weakConceptAnalyzer;

    @Mock
    private ConceptRelationshipAnalyzer relationshipAnalyzer;

    private KnowledgeGapAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new KnowledgeGapAnalyzer(prerequisiteAnalyzer, dependencyAnalyzer, masteryGapAnalyzer,
                weakConceptAnalyzer, relationshipAnalyzer);
    }

    private KnowledgeGapContext context(List<KnowledgeGapContext.InteractionSnapshot> interactions,
                                         LearningAnalyticsScore.Band masteryBand, List<String> weakTopics) {
        return new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED", RecommendationResult.Priority.MEDIUM,
                weakTopics, "VISUAL", List.of("Arrays"), List.of("Recursion"), interactions, List.of(),
                List.of(), List.of(), masteryBand, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 2);
    }

    @Test
    void analyzeAggregatesAllAnalyzerResultsIntoProfile() {
        KnowledgeGapContext context = context(List.of(), LearningAnalyticsScore.Band.MEDIUM, List.of());

        KnowledgeGap prereqGap = KnowledgeGap.of(KnowledgeGap.Type.PREREQUISITE_GAP, "Loops", null,
                KnowledgeGapScore.of(0.7), KnowledgeGapConfidence.of(0.7), "reason");
        KnowledgeGap masteryGap = KnowledgeGap.of(KnowledgeGap.Type.INCOMPLETE_MASTERY, "Recursion", null,
                KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.6), "reason");
        KnowledgeGap weakGap = KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, "Recursion", null,
                KnowledgeGapScore.of(0.6), KnowledgeGapConfidence.of(0.7), "reason");
        ConceptDependencyAnalyzer.Finding finding = new ConceptDependencyAnalyzer.Finding("Recursion",
                List.of("Loops"), KnowledgeGapScore.of(0.5));

        when(prerequisiteAnalyzer.analyze(context))
                .thenReturn(new PrerequisiteAnalyzer.Result(List.of(prereqGap), KnowledgeGapConfidence.of(0.7)));
        when(dependencyAnalyzer.analyze(context))
                .thenReturn(new ConceptDependencyAnalyzer.Result(List.of(finding), KnowledgeGapConfidence.of(0.65)));
        when(masteryGapAnalyzer.analyze(context))
                .thenReturn(new MasteryGapAnalyzer.Result(List.of(masteryGap), KnowledgeGapConfidence.of(0.6)));
        when(weakConceptAnalyzer.analyze(context))
                .thenReturn(new WeakConceptAnalyzer.Result(List.of(weakGap), KnowledgeGapConfidence.of(0.7)));
        when(relationshipAnalyzer.analyze(context))
                .thenReturn(new ConceptRelationshipAnalyzer.Result(List.of(), List.of(), KnowledgeGapConfidence.of(0.3)));

        KnowledgeGapProfile profile = analyzer.analyze(context);

        assertThat(profile.prerequisiteGaps()).containsExactly(prereqGap);
        assertThat(profile.masteryGaps()).containsExactly(masteryGap);
        assertThat(profile.weakConcepts()).containsExactly(weakGap);
        assertThat(profile.dependencyFindings()).containsExactly(finding);
        assertThat(profile.overallSeverity().value()).isGreaterThan(0.0);
        assertThat(profile.overallConfidence().value()).isGreaterThan(0.0);
        assertThat(profile.reasons()).isNotEmpty();

        verify(prerequisiteAnalyzer).analyze(context);
        verify(dependencyAnalyzer).analyze(context);
        verify(masteryGapAnalyzer).analyze(context);
        verify(weakConceptAnalyzer).analyze(context);
        verify(relationshipAnalyzer).analyze(context);
    }

    @Test
    void analyzeDetectsRepeatedMistakesFromInteractionHistory() {
        List<KnowledgeGapContext.InteractionSnapshot> interactions = List.of(
                new KnowledgeGapContext.InteractionSnapshot("QUIZ", "INCORRECT", 0.3, 0.5, 1, null),
                new KnowledgeGapContext.InteractionSnapshot("QUIZ", "INCORRECT", 0.2, 0.4, 2, null));
        KnowledgeGapContext context = context(interactions, LearningAnalyticsScore.Band.MEDIUM, List.of());

        when(prerequisiteAnalyzer.analyze(context))
                .thenReturn(new PrerequisiteAnalyzer.Result(List.of(), KnowledgeGapConfidence.of(0.3)));
        when(dependencyAnalyzer.analyze(context))
                .thenReturn(new ConceptDependencyAnalyzer.Result(List.of(), KnowledgeGapConfidence.of(0.3)));
        when(masteryGapAnalyzer.analyze(context))
                .thenReturn(new MasteryGapAnalyzer.Result(List.of(), KnowledgeGapConfidence.of(0.3)));
        when(weakConceptAnalyzer.analyze(context))
                .thenReturn(new WeakConceptAnalyzer.Result(List.of(), KnowledgeGapConfidence.of(0.3)));
        when(relationshipAnalyzer.analyze(context))
                .thenReturn(new ConceptRelationshipAnalyzer.Result(List.of(), List.of(), KnowledgeGapConfidence.of(0.3)));

        KnowledgeGapProfile profile = analyzer.analyze(context);

        assertThat(profile.revisionNeeds()).hasSize(1);
        assertThat(profile.revisionNeeds().get(0).type()).isEqualTo(KnowledgeGap.Type.REPEATED_MISTAKE);
        assertThat(profile.revisionNeeds().get(0).conceptName()).isEqualTo("QUIZ");
    }

    @Test
    void analyzeDetectsRevisionNeededFromLowMasteryBandAndWeakTopics() {
        KnowledgeGapContext context = context(List.of(), LearningAnalyticsScore.Band.LOW, List.of("Recursion"));

        when(prerequisiteAnalyzer.analyze(context))
                .thenReturn(new PrerequisiteAnalyzer.Result(List.of(), KnowledgeGapConfidence.of(0.3)));
        when(dependencyAnalyzer.analyze(context))
                .thenReturn(new ConceptDependencyAnalyzer.Result(List.of(), KnowledgeGapConfidence.of(0.3)));
        when(masteryGapAnalyzer.analyze(context))
                .thenReturn(new MasteryGapAnalyzer.Result(List.of(), KnowledgeGapConfidence.of(0.3)));
        when(weakConceptAnalyzer.analyze(context))
                .thenReturn(new WeakConceptAnalyzer.Result(List.of(), KnowledgeGapConfidence.of(0.3)));
        when(relationshipAnalyzer.analyze(context))
                .thenReturn(new ConceptRelationshipAnalyzer.Result(List.of(), List.of(), KnowledgeGapConfidence.of(0.3)));

        KnowledgeGapProfile profile = analyzer.analyze(context);

        assertThat(profile.revisionNeeds()).hasSize(1);
        assertThat(profile.revisionNeeds().get(0).type()).isEqualTo(KnowledgeGap.Type.REVISION_NEEDED);
        assertThat(profile.revisionNeeds().get(0).conceptName()).isEqualTo("Recursion");
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
