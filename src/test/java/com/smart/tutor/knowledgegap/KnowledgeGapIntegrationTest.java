package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.model.Concept;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import com.smart.tutor.service.KnowledgeGraphService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeGapIntegrationTest {

    @Mock
    private ConceptRepository conceptRepository;

    @Mock
    private StudentConceptMasteryRepository masteryRepository;

    @Mock
    private KnowledgeGraphService knowledgeGraphService;

    private KnowledgeGapEngine engine;
    private KnowledgeGapFactory factory;

    @BeforeEach
    void setUp() {
        PrerequisiteAnalyzer prerequisiteAnalyzer = new PrerequisiteAnalyzer(conceptRepository, knowledgeGraphService);
        ConceptDependencyAnalyzer dependencyAnalyzer =
                new ConceptDependencyAnalyzer(conceptRepository, knowledgeGraphService);
        MasteryGapAnalyzer masteryGapAnalyzer = new MasteryGapAnalyzer(conceptRepository, masteryRepository);
        WeakConceptAnalyzer weakConceptAnalyzer = new WeakConceptAnalyzer();
        ConceptRelationshipAnalyzer relationshipAnalyzer =
                new ConceptRelationshipAnalyzer(conceptRepository, masteryRepository);

        KnowledgeGapAnalyzer analyzer = new KnowledgeGapAnalyzer(prerequisiteAnalyzer, dependencyAnalyzer,
                masteryGapAnalyzer, weakConceptAnalyzer, relationshipAnalyzer);
        KnowledgeGapManager manager = new KnowledgeGapManager(analyzer);
        engine = new KnowledgeGapEngine(manager);
        factory = new KnowledgeGapFactory();
    }

    private Concept concept(Long id, String name) {
        Concept concept = new Concept();
        concept.setId(id);
        concept.setName(name);
        return concept;
    }

    @Test
    void fullPipelineProducesReportWithWeakConceptAndPrerequisiteGap() {
        KnowledgeGapContext context = new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED",
                RecommendationResult.Priority.MEDIUM, List.of("Recursion"), "VISUAL", List.of(), List.of("Recursion"),
                List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 0);

        Concept recursion = concept(2L, "Recursion");
        Concept loops = concept(1L, "Loops");

        when(conceptRepository.findByName("Recursion")).thenReturn(Optional.of(recursion));
        when(knowledgeGraphService.findWeakestUpstreamConcept(1L, 2L)).thenReturn(Optional.of(loops));
        when(knowledgeGraphService.buildRecommendedPath(1L, 2L)).thenReturn(List.of());
        when(masteryRepository.findByStudentIdAndConceptId(1L, 2L)).thenReturn(Optional.empty());
        when(masteryRepository.findByStudentId(1L)).thenReturn(List.of());

        KnowledgeGapResult result = engine.detect(context);
        KnowledgeGapReport report = factory.build(1L, context, result);

        assertThat(report.gapId()).startsWith("gap-1-");
        assertThat(report.studentId()).isEqualTo(1L);
        assertThat(report.weakConcepts()).hasSize(1);
        assertThat(report.prerequisiteGaps()).hasSize(1);
        assertThat(report.recommendedRevisionAreas()).contains("Recursion", "Loops");
        assertThat(report.summary().headline()).contains("gap(s)");
    }

    @Test
    void fullPipelineProducesLowSeverityReportWhenNoGapsDetected() {
        KnowledgeGapContext context = new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED",
                RecommendationResult.Priority.LOW, List.of(), "VISUAL", List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), LearningAnalyticsScore.Band.HIGH, LearningAnalyticsScore.Band.HIGH,
                LearningAnalyticsScore.Band.HIGH, LearningAnalyticsScore.Band.HIGH, 0);

        when(masteryRepository.findByStudentId(1L)).thenReturn(List.of());

        KnowledgeGapResult result = engine.detect(context);
        KnowledgeGapReport report = factory.build(1L, context, result);

        assertThat(report.weakConcepts()).isEmpty();
        assertThat(report.prerequisiteGaps()).isEmpty();
        assertThat(report.masteryGaps()).isEmpty();
        assertThat(report.missingConcepts()).isEmpty();
    }
}
