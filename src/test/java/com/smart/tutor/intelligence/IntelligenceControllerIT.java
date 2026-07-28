package com.smart.tutor.intelligence;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.reflection.SelfReflectionService;
import com.smart.tutor.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IntelligenceControllerIT {

    private static final long STUDENT_ID = 6161L;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AnalyticsService analyticsService;

    @MockBean
    private PersonalizationService personalizationService;

    @MockBean
    private SelfReflectionService selfReflectionService;

    @MockBean
    private KnowledgeGapService knowledgeGapService;

    @MockBean
    private RecommendationService recommendationService;

    @MockBean
    private LearningAnalyticsService learningAnalyticsService;

    @MockBean
    private GoalLearningPathService goalLearningPathService;

    @BeforeEach
    void setUp() {
        StudentDashboardResponse dashboard = new StudentDashboardResponse();
        dashboard.setOverallMasteryPercent(65.0);
        when(analyticsService.buildStudentDashboard(anyLong())).thenReturn(dashboard);
        when(personalizationService.preview(anyLong())).thenReturn(InsightsTestFixtures.personalizationProfile());
        when(recommendationService.preview(anyLong())).thenReturn(InsightsTestFixtures.recommendationResult());
        when(learningAnalyticsService.preview(anyLong())).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(anyLong())).thenReturn(InsightsTestFixtures.learningPathResult());
        when(selfReflectionService.preview(anyLong())).thenReturn(ReflectionFixtures.report(STUDENT_ID));
        when(knowledgeGapService.preview(anyLong())).thenReturn(KnowledgeGapFixtures.report(STUDENT_ID));
    }

    @Test
    void studentDashboardAssemblesUnifiedProfile() throws Exception {
        mockMvc.perform(get("/api/v1/intelligence/{studentId}/student-dashboard", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$.academicPerformance.overallMasteryPercent").value(65.0))
                .andExpect(jsonPath("$.reflection.headline").exists())
                .andExpect(jsonPath("$.knowledgeGaps.headline").exists())
                .andExpect(jsonPath("$.confidenceScore").exists())
                .andExpect(jsonPath("$.explanation.contributingModules").isArray());
    }
}
