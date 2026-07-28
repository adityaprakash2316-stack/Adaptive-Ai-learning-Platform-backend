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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConceptDependencyAnalyzerTest {

    @Mock
    private ConceptRepository conceptRepository;

    @Mock
    private KnowledgeGraphService knowledgeGraphService;

    private ConceptDependencyAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new ConceptDependencyAnalyzer(conceptRepository, knowledgeGraphService);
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
    void analyzeBuildsFindingFromUnmasteredDependencyChain() {
        KnowledgeGapContext context = context(List.of("Recursion"));
        Concept recursion = concept(2L, "Recursion");
        Concept loops = concept(1L, "Loops");

        when(conceptRepository.findByName("Recursion")).thenReturn(Optional.of(recursion));
        when(knowledgeGraphService.buildRecommendedPath(1L, 2L)).thenReturn(List.of(loops));

        ConceptDependencyAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).hasSize(1);
        assertThat(result.items().get(0).conceptName()).isEqualTo("Recursion");
        assertThat(result.items().get(0).unmasteredDependencyChain()).containsExactly("Loops");
        assertThat(result.confidence().value()).isEqualTo(0.65);
    }

    @Test
    void analyzeSkipsWhenDependencyChainIsEmpty() {
        KnowledgeGapContext context = context(List.of("Recursion"));
        Concept recursion = concept(2L, "Recursion");

        when(conceptRepository.findByName("Recursion")).thenReturn(Optional.of(recursion));
        when(knowledgeGraphService.buildRecommendedPath(1L, 2L)).thenReturn(List.of());

        ConceptDependencyAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).isEmpty();
        assertThat(result.confidence().value()).isEqualTo(0.3);
    }

    @Test
    void analyzeSkipsUnknownConcepts() {
        KnowledgeGapContext context = context(List.of("Unknown"));
        when(conceptRepository.findByName("Unknown")).thenReturn(Optional.empty());

        ConceptDependencyAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).isEmpty();
    }

    @Test
    void findingRejectsNullConceptName() {
        assertThatThrownBy(() -> new ConceptDependencyAnalyzer.Finding(null, List.of(), KnowledgeGapScore.of(0.5)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
