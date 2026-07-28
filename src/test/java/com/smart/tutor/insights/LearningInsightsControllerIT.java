package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.model.Student;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.repository.StudentRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LearningInsightsControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @MockBean
    private LearningAnalyticsService learningAnalyticsService;

    @MockBean
    private GoalLearningPathService goalLearningPathService;

    @MockBean
    private RecommendationService recommendationService;

    @MockBean
    private PersonalizationService personalizationService;

    private Long studentId;

    @BeforeEach
    void setUp() {
        Student student = new Student();
        student.setName("Ada Lovelace");
        student.setEmail("ada-" + System.nanoTime() + "@example.com");
        studentId = studentRepository.save(student).getId();

        when(learningAnalyticsService.preview(anyLong())).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(anyLong())).thenReturn(InsightsTestFixtures.learningPathResult());
        when(recommendationService.preview(anyLong())).thenReturn(InsightsTestFixtures.recommendationResult());
        when(personalizationService.preview(anyLong())).thenReturn(InsightsTestFixtures.personalizationProfile());
    }

    @Test
    void reportReturnsPersonalizedLearningReport() throws Exception {
        mockMvc.perform(get("/api/learning-insights/report/{studentId}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(studentId))
                .andExpect(jsonPath("$.headline").exists())
                .andExpect(jsonPath("$.goalAchievement.totalGoals").value(1));
    }

    @Test
    void generatePersistsHistoryAndReturnsInsightId() throws Exception {
        mockMvc.perform(post("/api/learning-insights/report/{studentId}/generate", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.insightId").exists());

        mockMvc.perform(get("/api/learning-insights/history/{studentId}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(studentId));
    }

    @Test
    void teacherDashboardAggregatesRequestedStudents() throws Exception {
        mockMvc.perform(get("/api/learning-insights/teacher-dashboard").param("studentIds", String.valueOf(studentId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentCount").value(1));
    }

    @Test
    void exportCsvReturnsCsvContent() throws Exception {
        mockMvc.perform(get("/api/learning-insights/export/{studentId}/csv", studentId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));
    }

    @Test
    void exportPdfReturnsPdfContent() throws Exception {
        mockMvc.perform(get("/api/learning-insights/export/{studentId}/pdf", studentId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/pdf"));
    }
}
