package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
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
class MasteryGapAnalyzerTest {

    @Mock
    private ConceptRepository conceptRepository;

    @Mock
    private StudentConceptMasteryRepository masteryRepository;

    private MasteryGapAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new MasteryGapAnalyzer(conceptRepository, masteryRepository);
    }

    private KnowledgeGapContext context(List<String> weakConcepts, List<String> strongConcepts) {
        return new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED", RecommendationResult.Priority.MEDIUM,
                List.of(), "VISUAL", strongConcepts, weakConcepts, List.of(), List.of(), List.of(), List.of(),
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    private Concept concept(Long id, String name) {
        Concept concept = new Concept();
        concept.setId(id);
        concept.setName(name);
        return concept;
    }

    private StudentConceptMastery mastery(Long conceptId, double score) {
        StudentConceptMastery mastery = new StudentConceptMastery();
        mastery.setConceptId(conceptId);
        mastery.setMasteryScore(score);
        return mastery;
    }

    @Test
    void analyzeFlagsIncompleteMasteryBelowThreshold() {
        KnowledgeGapContext context = context(List.of("Recursion"), List.of());
        Concept recursion = concept(1L, "Recursion");

        when(conceptRepository.findByName("Recursion")).thenReturn(Optional.of(recursion));
        when(masteryRepository.findByStudentIdAndConceptId(1L, 1L))
                .thenReturn(Optional.of(mastery(1L, 0.3)));

        MasteryGapAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).hasSize(1);
        assertThat(result.items().get(0).type()).isEqualTo(KnowledgeGap.Type.INCOMPLETE_MASTERY);
        assertThat(result.items().get(0).conceptName()).isEqualTo("Recursion");
        assertThat(result.confidence().value()).isEqualTo(0.65);
    }

    @Test
    void analyzeSkipsConceptsAboveMasteryThreshold() {
        KnowledgeGapContext context = context(List.of("Recursion"), List.of());
        Concept recursion = concept(1L, "Recursion");

        when(conceptRepository.findByName("Recursion")).thenReturn(Optional.of(recursion));
        when(masteryRepository.findByStudentIdAndConceptId(1L, 1L))
                .thenReturn(Optional.of(mastery(1L, 0.8)));

        MasteryGapAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).isEmpty();
    }

    @Test
    void analyzeSkipsConceptsWithZeroMastery() {
        KnowledgeGapContext context = context(List.of("Recursion"), List.of());
        Concept recursion = concept(1L, "Recursion");

        when(conceptRepository.findByName("Recursion")).thenReturn(Optional.of(recursion));
        when(masteryRepository.findByStudentIdAndConceptId(1L, 1L)).thenReturn(Optional.empty());

        MasteryGapAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.items()).isEmpty();
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
