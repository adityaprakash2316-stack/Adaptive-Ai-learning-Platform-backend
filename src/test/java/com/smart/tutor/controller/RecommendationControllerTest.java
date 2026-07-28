package com.smart.tutor.controller;

import com.smart.tutor.model.RecommendationHistory;
import com.smart.tutor.recommendation.RecommendationConfidence;
import com.smart.tutor.recommendation.RecommendationMapper;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationScore;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.recommendation.RecommendationStatistics;
import com.smart.tutor.recommendation.RecommendationStatisticsService;
import com.smart.tutor.recommendation.RecommendationSummary;
import com.smart.tutor.recommendation.dto.RecommendationDTO;
import com.smart.tutor.recommendation.dto.RecommendationGenerateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationControllerTest {

    @Mock
    private RecommendationService recommendationService;

    @Mock
    private RecommendationMapper mapper;

    @Mock
    private RecommendationStatisticsService statisticsService;

    private RecommendationController controller;

    @BeforeEach
    void setUp() {
        controller = new RecommendationController(recommendationService, mapper, statisticsService);
    }

    private RecommendationResult result() {
        RecommendationScore score = RecommendationScore.of(0.5);
        RecommendationConfidence confidence = RecommendationConfidence.of(0.5);
        RecommendationSummary summary = RecommendationSummary.of("Headline", List.of());
        return RecommendationResult.of("recommendation-1-100", 1L, List.of(), List.of(), List.of(), List.of(),
                RecommendationResult.Priority.MEDIUM, score, confidence, List.of(), summary);
    }

    private RecommendationDTO dto() {
        RecommendationResult result = result();
        return new RecommendationDTO(result.recommendationId(), result.studentId(), result.recommendedTopics(),
                result.recommendedPractice(), result.recommendedRevision(), result.recommendedResources(),
                result.priority(), result.score().value(), result.score().band(), result.confidence().value(),
                result.confidence().band(), result.reasons(), result.summary().headline(),
                result.summary().highlights(), result.timestamp());
    }

    @Test
    void generateDelegatesToRecommendationServiceAndMapsToDto() {
        RecommendationResult result = result();
        RecommendationDTO dto = dto();
        when(recommendationService.generate(1L)).thenReturn(result);
        when(mapper.toDto(result)).thenReturn(dto);

        var response = controller.generate(new RecommendationGenerateRequest(1L));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(dto);
        verify(recommendationService).generate(1L);
    }

    @Test
    void studentDelegatesToRecommendationServicePreviewAndMapsToDto() {
        RecommendationResult result = result();
        RecommendationDTO dto = dto();
        when(recommendationService.preview(1L)).thenReturn(result);
        when(mapper.toDto(result)).thenReturn(dto);

        var response = controller.student(1L);

        assertThat(response.getBody()).isEqualTo(dto);
        verify(recommendationService).preview(1L);
    }

    @Test
    void historyDelegatesToRecommendationServiceHistoryForStudent() {
        when(recommendationService.historyForStudent(1L)).thenReturn(List.of(new RecommendationHistory()));

        var response = controller.history(1L);

        assertThat(response.getBody()).hasSize(1);
        verify(recommendationService).historyForStudent(1L);
    }

    @Test
    void statisticsDelegatesToRecommendationStatisticsService() {
        RecommendationStatistics statistics = RecommendationStatistics.empty();
        when(statisticsService.compute()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
        verify(statisticsService).compute();
    }
}
