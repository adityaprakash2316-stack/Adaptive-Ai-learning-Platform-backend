package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.model.Concept;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.service.KnowledgeGraphService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrerequisiteAnalyzerTest {

    @Mock
    private ConceptRepository conceptRepository;

    @Mock
    private KnowledgeGraphService knowledgeGraphService;

    private PrerequisiteAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new PrerequisiteAnalyzer(conceptRepository, knowledgeGraphService);
    }

    private KnowledgeGapContext context(List<String> weakConcepts) {
        return new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED", RecommendationResult.Priority.MEDIUM,
                List.of(), "VISUAL", List.of(), weakConcepts, List.of(), List.of(), List.of(), List.of(),
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    private Concept concept(Long id, String name) {
        Concept concept = new Concept();
        concept.setId(id);
        concept.setName(name);
        return concept;
    }

    @Test
    void analyzeAddsPrerequisiteGapWhenWeakestUpstreamConceptFound() {
        KnowledgeGapContext context = context(List.of("Recursion"));
        Concept recursion = concept(2L, "Recursion");
        Concept loops = concept(1L, "Loops");

        when(conceptRepository.findByName("Recursion")).thenReturn(Optional.of(recursion));
        when(knowledgeGraphService.findWeakestUpstreamConcept(1L, 2L)).thenReturn(Optional.of(loops));

        PrerequisiteAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).hasSize(1);
        assertThat(result.items().get(0).conceptName()).isEqualTo("Loops");
        assertThat(result.items().get(0).type()).isEqualTo(KnowledgeGap.Type.PREREQUISITE_GAP);
        assertThat(result.confidence().value()).isEqualTo(0.7);
        verify(knowledgeGraphService).findWeakestUpstreamConcept(1L, 2L);
    }

    @Test
    void analyzeSkipsConceptsNotFoundInRepository() {
        KnowledgeGapContext context = context(List.of("Unknown"));
        when(conceptRepository.findByName("Unknown")).thenReturn(Optional.empty());

        PrerequisiteAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).isEmpty();
    }

    @Test
    void analyzeReturnsLowConfidenceWhenNoWeakConcepts() {
        KnowledgeGapContext context = context(List.of());

        PrerequisiteAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).isEmpty();
        assertThat(result.confidence().value()).isEqualTo(0.3);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
