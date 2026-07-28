package com.smart.tutor.intelligence;

import com.smart.tutor.achievement.AchievementService;
import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.knowledgegap.KnowledgeGapMapper;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.knowledgegap.KnowledgeGapSummary;
import com.smart.tutor.knowledgegap.dto.KnowledgeGapDTO;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.reflection.ReflectionConfidence;
import com.smart.tutor.reflection.ReflectionMapper;
import com.smart.tutor.reflection.ReflectionReport;
import com.smart.tutor.reflection.ReflectionScore;
import com.smart.tutor.reflection.ReflectionSummary;
import com.smart.tutor.reflection.SelfReflectionService;
import com.smart.tutor.reflection.dto.ReflectionDTO;
import com.smart.tutor.service.AnalyticsService;
import com.smart.tutor.success.StudentRiskProfile;
import com.smart.tutor.success.StudentSuccessService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IntelligenceServiceTest {

    @Mock private AnalyticsService analyticsService;
    @Mock private PersonalizationService personalizationService;
    @Mock private SelfReflectionService selfReflectionService;
    @Mock private ReflectionMapper reflectionMapper;
    @Mock private KnowledgeGapService knowledgeGapService;
    @Mock private KnowledgeGapMapper knowledgeGapMapper;
    @Mock private RecommendationService recommendationService;
    @Mock private StudentSuccessService studentSuccessService;
    @Mock private AchievementService achievementService;

    @Test
    void assemblesUnifiedProfileFromAllModules() {
        Long studentId = 1L;

        StudentDashboardResponse dashboard = new StudentDashboardResponse();
        dashboard.setOverallMasteryPercent(70.0);
        when(analyticsService.buildStudentDashboard(studentId)).thenReturn(dashboard);

        when(personalizationService.preview(studentId)).thenReturn(InsightsTestFixtures.personalizationProfile());

        ReflectionReport reflectionReport = new ReflectionReport("refl-1", studentId,
                ReflectionScore.of(0.7), ReflectionScore.of(0.7), ReflectionScore.of(0.7), ReflectionScore.of(0.7),
                ReflectionScore.of(0.7), ReflectionScore.of(0.7), ReflectionScore.of(0.7), List.of(), List.of(),
                List.of(), ReflectionConfidence.of(0.6), List.of(), new ReflectionSummary("Reflection headline", List.of()),
                LocalDateTime.now());
        when(selfReflectionService.preview(studentId)).thenReturn(reflectionReport);
        ReflectionDTO reflectionDto = new ReflectionDTO("refl-1", studentId, 0.7, ReflectionScore.Band.MEDIUM,
                0.7, 0.7, 0.7, 0.7, 0.7, 0.7, List.of(), List.of(), List.of(), 0.6,
                ReflectionConfidence.Band.MEDIUM, List.of(), "Reflection headline", List.of(), LocalDateTime.now());
        when(reflectionMapper.toDto(reflectionReport)).thenReturn(reflectionDto);

        KnowledgeGapReport gapReport = new KnowledgeGapReport("gap-1", studentId, List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), KnowledgeGapScore.of(0.3), KnowledgeGapConfidence.of(0.6),
                List.of(), new KnowledgeGapSummary("Gap headline", List.of()), LocalDateTime.now());
        when(knowledgeGapService.preview(studentId)).thenReturn(gapReport);
        KnowledgeGapDTO gapDto = new KnowledgeGapDTO("gap-1", studentId, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), 0.3, KnowledgeGapScore.Band.LOW, 0.6,
                KnowledgeGapConfidence.Band.MEDIUM, List.of(), "Gap headline", List.of(), LocalDateTime.now());
        when(knowledgeGapMapper.toDto(gapReport)).thenReturn(gapDto);

        when(recommendationService.preview(studentId)).thenReturn(InsightsTestFixtures.recommendationResult());

        StudentRiskProfile risk = new StudentRiskProfile(studentId, false, List.of(), LocalDateTime.now());
        when(studentSuccessService.risk(studentId)).thenReturn(risk);
        when(studentSuccessService.interventions(studentId)).thenReturn(List.of());
        when(achievementService.list(studentId)).thenReturn(List.of());

        IntelligenceService service = new IntelligenceService(analyticsService, personalizationService,
                selfReflectionService, reflectionMapper, knowledgeGapService, knowledgeGapMapper,
                recommendationService, studentSuccessService, achievementService);

        UnifiedStudentIntelligenceProfile profile = service.studentDashboard(studentId);

        assertThat(profile.studentId()).isEqualTo(studentId);
        assertThat(profile.academicPerformance().getOverallMasteryPercent()).isEqualTo(70.0);
        assertThat(profile.reflection()).isEqualTo(reflectionDto);
        assertThat(profile.knowledgeGaps()).isEqualTo(gapDto);
        assertThat(profile.confidenceScore()).isBetween(0.0, 1.0);
        assertThat(profile.explanation().contributingModules()).isNotEmpty();
    }
}
