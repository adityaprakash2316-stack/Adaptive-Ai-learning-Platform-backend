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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConceptRelationshipAnalyzerTest {

    @Mock
    private ConceptRepository conceptRepository;

    @Mock
    private StudentConceptMasteryRepository masteryRepository;

    private ConceptRelationshipAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new ConceptRelationshipAnalyzer(conceptRepository, masteryRepository);
    }

    private KnowledgeGapContext context(List<String> strongConcepts) {
        return new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED", RecommendationResult.Priority.MEDIUM,
                List.of(), "VISUAL", strongConcepts, List.of(), List.of(), List.of(), List.of(), List.of(),
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    private Concept concept(Long id, String name, String subject) {
        Concept concept = new Concept();
        concept.setId(id);
        concept.setName(name);
        concept.setSubject(subject);
        return concept;
    }

    @Test
    void analyzeDetectsMissingConceptsInSameSubjectNotYetMastered() {
        KnowledgeGapContext context = context(List.of("Arrays"));
        Concept arrays = concept(1L, "Arrays", "programming");
        Concept recursion = concept(2L, "Recursion", "programming");

        when(conceptRepository.findByName("Arrays")).thenReturn(Optional.of(arrays));
        when(masteryRepository.findByStudentId(1L)).thenReturn(List.of());
        when(conceptRepository.findBySubject("programming")).thenReturn(List.of(arrays, recursion));

        ConceptRelationshipAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.missingConcepts()).hasSize(1);
        assertThat(result.missingConcepts().get(0).conceptName()).isEqualTo("Recursion");
    }

    @Test
    void analyzeDetectsForgottenConceptsPastThreshold() {
        KnowledgeGapContext context = context(List.of());
        StudentConceptMastery mastery = new StudentConceptMastery();
        mastery.setConceptId(3L);
        mastery.setMasteryScore(0.45);
        mastery.setLastPracticed(LocalDateTime.now().minusDays(45));

        Concept loops = concept(3L, "Loops", "programming");

        when(masteryRepository.findByStudentId(1L)).thenReturn(List.of(mastery));
        when(conceptRepository.findById(3L)).thenReturn(Optional.of(loops));

        ConceptRelationshipAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.forgottenConcepts()).hasSize(1);
        assertThat(result.forgottenConcepts().get(0).conceptName()).isEqualTo("Loops");
        assertThat(result.forgottenConcepts().get(0).type()).isEqualTo(KnowledgeGap.Type.FORGOTTEN_CONCEPT);
    }

    @Test
    void analyzeSkipsRecentlyPracticedConcepts() {
        KnowledgeGapContext context = context(List.of());
        StudentConceptMastery mastery = new StudentConceptMastery();
        mastery.setConceptId(3L);
        mastery.setMasteryScore(0.45);
        mastery.setLastPracticed(LocalDateTime.now().minusDays(1));

        when(masteryRepository.findByStudentId(1L)).thenReturn(List.of(mastery));

        ConceptRelationshipAnalyzer.Result result = analyzer.analyze(context);

        assertThat(result.forgottenConcepts()).isEmpty();
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void resultRejectsNullConfidence() {
        assertThatThrownBy(() -> new ConceptRelationshipAnalyzer.Result(List.of(), List.of(), null))
                .isInstanceOf(NullPointerException.class);
    }
}
