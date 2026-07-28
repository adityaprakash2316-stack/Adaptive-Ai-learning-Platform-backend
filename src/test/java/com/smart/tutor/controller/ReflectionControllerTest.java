package com.smart.tutor.controller;

import com.smart.tutor.model.ReflectionHistory;
import com.smart.tutor.reflection.ReflectionConfidence;
import com.smart.tutor.reflection.ReflectionMapper;
import com.smart.tutor.reflection.ReflectionReport;
import com.smart.tutor.reflection.ReflectionScore;
import com.smart.tutor.reflection.ReflectionStatistics;
import com.smart.tutor.reflection.ReflectionStatisticsService;
import com.smart.tutor.reflection.ReflectionSummary;
import com.smart.tutor.reflection.ReflectionUpstreamUnavailableException;
import com.smart.tutor.reflection.SelfReflectionService;
import com.smart.tutor.reflection.dto.ReflectionDTO;
import com.smart.tutor.reflection.dto.ReflectionRequest;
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
class ReflectionControllerTest {

    @Mock
    private SelfReflectionService reflectionService;

    @Mock
    private ReflectionMapper mapper;

    @Mock
    private ReflectionStatisticsService statisticsService;

    private ReflectionController controller;

    @BeforeEach
    void setUp() {
        controller = new ReflectionController(reflectionService, mapper, statisticsService);
    }

    private ReflectionReport report() {
        ReflectionScore score = ReflectionScore.of(0.6);
        ReflectionConfidence confidence = ReflectionConfidence.of(0.6);
        ReflectionSummary summary = ReflectionSummary.of("Headline", List.of());
        return ReflectionReport.of("reflection-1-100", 1L, score, score, score, score, score, score, score,
                List.of(), List.of(), List.of(), confidence, List.of(), summary);
    }

    private ReflectionDTO dto() {
        ReflectionReport report = report();
        return new ReflectionDTO(report.reflectionId(), report.studentId(), 0.6, ReflectionScore.Band.MEDIUM, 0.6,
                0.6, 0.6, 0.6, 0.6, 0.6, List.of(), List.of(), List.of(), 0.6, ReflectionConfidence.Band.MEDIUM,
                List.of(), "Headline", List.of(), report.timestamp());
    }

    @Test
    void evaluateDelegatesToServiceAndMapper() {
        ReflectionReport report = report();
        ReflectionDTO expectedDto = dto();
        when(reflectionService.evaluate(1L)).thenReturn(report);
        when(mapper.toDto(report)).thenReturn(expectedDto);

        var response = controller.evaluate(new ReflectionRequest(1L));

        assertThat(response.getBody()).isEqualTo(expectedDto);
        verify(reflectionService).evaluate(1L);
    }

    @Test
    void studentDelegatesToServicePreviewAndMapper() {
        ReflectionReport report = report();
        ReflectionDTO expectedDto = dto();
        when(reflectionService.preview(1L)).thenReturn(report);
        when(mapper.toDto(report)).thenReturn(expectedDto);

        var response = controller.student(1L);

        assertThat(response.getBody()).isEqualTo(expectedDto);
        verify(reflectionService).preview(1L);
    }

    @Test
    void historyDelegatesToService() {
        when(reflectionService.historyForStudent(1L)).thenReturn(List.of(new ReflectionHistory()));

        var response = controller.history(1L);

        assertThat(response.getBody()).hasSize(1);
        verify(reflectionService).historyForStudent(1L);
    }

    @Test
    void statisticsDelegatesToStatisticsService() {
        ReflectionStatistics statistics = new ReflectionStatistics(5, 0.6, 0.6, Map.of("MEDIUM", 5L));
        when(statisticsService.compute()).thenReturn(statistics);

        var response = controller.statistics();

        assertThat(response.getBody()).isEqualTo(statistics);
    }

    @Test
    void handleUpstreamUnavailableReturns503WithEngineAndStudentDetails() {
        ReflectionUpstreamUnavailableException exception = new ReflectionUpstreamUnavailableException(
                "personalization", 1L, new RuntimeException("boom"));

        var response = controller.handleUpstreamUnavailable(exception);

        assertThat(response.getStatusCode().value()).isEqualTo(503);
        assertThat(response.getBody()).isNotNull();
    }
}
