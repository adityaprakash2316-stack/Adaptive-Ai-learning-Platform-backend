package com.smart.tutor.controller;

import com.smart.tutor.analytics.AnalyticsMapper;
import com.smart.tutor.analytics.AnalyticsStatistics;
import com.smart.tutor.analytics.AnalyticsStatisticsService;
import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningAnalyticsSummary;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.analytics.dto.AnalyticsDTO;
import com.smart.tutor.analytics.dto.AnalyticsGenerateRequest;
import com.smart.tutor.model.AnalyticsHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningAnalyticsControllerTest {

    @Mock
    private LearningAnalyticsService analyticsService;

    @Mock
    private AnalyticsMapper mapper;

    @Mock
    private AnalyticsStatisticsService statisticsService;

    private LearningAnalyticsController controller;

    @BeforeEach
    void setUp() {
        controller = new LearningAnalyticsController(analyticsService, mapper, statisticsService);
    }

    private LearningAnalyticsReport report() {
        LearningStatistics stats = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.5),
                LearningAnalyticsTrend.of("mastery", List.of()), 1);
        return LearningAnalyticsReport.of("analytics-1", 1L, LearningAnalyticsSummary.of("Headline", List.of()),
                stats, stats, stats, LearningAnalyticsScore.of(0.5), List.of(), List.of(), Map.of());
    }

    private AnalyticsDTO dto() {
        LearningAnalyticsReport report = report();
        return new AnalyticsDTO(report.analyticsId(), report.studentId(), "Headline", List.of(), 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM, List.of(), List.of(),
                Map.of(), report.timestamp());
    }

    @Test
    void generateDelegatesToAnalyticsServiceAndMapsToDto() {
        LearningAnalyticsReport report = report();
        AnalyticsDTO dto = dto();
        when(analyticsService.generate(1L)).thenReturn(report);
        when(mapper.toDto(report)).thenReturn(dto);

        var response = controller.generate(new AnalyticsGenerateRequest(1L));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(dto);
        verify(analyticsService).generate(1L);
    }

    @Test
    void studentDelegatesToAnalyticsServiceHistoryForStudent() {
        when(analyticsService.historyForStudent(1L)).thenReturn(List.of(new AnalyticsHistory()));

        var response = controller.student(1L);

        assertThat(response.getBody()).hasSize(1);
        verify(analyticsService).historyForStudent(1L);
    }

    @Test
    void trendsDelegatesToAnalyticsServicePreviewAndReturnsTrendAnalysis() {
        LearningAnalyticsReport report = report();
        when(analyticsService.preview(1L)).thenReturn(report);

        var response = controller.trends(1L);

        assertThat(response.getBody()).isEqualTo(report.trendAnalysis());
        verify(analyticsService).preview(1L);
    }

    @Test
    void reportDelegatesToAnalyticsServicePreviewAndMapsToDto() {
        LearningAnalyticsReport report = report();
        AnalyticsDTO dto = dto();
        when(analyticsService.preview(1L)).thenReturn(report);
        when(mapper.toDto(report)).thenReturn(dto);

        var response = controller.report(1L);

        assertThat(response.getBody()).isEqualTo(dto);
        verify(analyticsService).preview(1L);
    }

    @Test
    void statisticsDelegatesToAnalyticsStatisticsService() {
        AnalyticsStatistics statistics = AnalyticsStatistics.empty();
        when(statisticsService.compute()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isSameAs(statistics);
        verify(statisticsService).compute();
    }
}
