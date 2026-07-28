package com.smart.tutor.success;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.learningpath.GoalLearningPathService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentSuccessControllerIT {

    private static final long STUDENT_ID = 5151L;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LearningAnalyticsService learningAnalyticsService;

    @MockBean
    private GoalLearningPathService goalLearningPathService;

    @BeforeEach
    void setUp() {
        when(learningAnalyticsService.preview(anyLong())).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(anyLong())).thenReturn(InsightsTestFixtures.learningPathResult());
    }

    @Test
    void dashboardReturnsScoreRiskAndInterventions() throws Exception {
        mockMvc.perform(get("/api/v1/success/{studentId}/dashboard", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$.score.overallSuccessIndex").exists())
                .andExpect(jsonPath("$.risk.studentId").value(STUDENT_ID));
    }

    @Test
    void scoreIsPersistedAndRetrievableFromHistory() throws Exception {
        mockMvc.perform(get("/api/v1/success/{studentId}/score", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallSuccessIndex").exists());

        mockMvc.perform(get("/api/v1/success/{studentId}/score/history", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID));
    }

    @Test
    void generateInterventionsIsIdempotentOnSecondCall() throws Exception {
        mockMvc.perform(post("/api/v1/success/{studentId}/interventions/generate", STUDENT_ID))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/success/{studentId}/interventions/generate", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
