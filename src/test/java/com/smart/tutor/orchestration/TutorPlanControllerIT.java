package com.smart.tutor.orchestration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.DecisionContextService;
import com.smart.tutor.decisioncontext.KnowledgeGraphSummary;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.SessionSnapshot;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.prediction.PredictionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Drives POST /api/v1/tutor-plan through the real Spring context (H2, "test"
 * profile -- see application-test.yml), exercising the real
 * ReasoningEngine/LearningDiagnosisEngine/StrategySelectionEngine/
 * ExecutionPlanningEngine/ExecutionPlanGenerator chain end to end. Setup
 * mirrors ReasoningControllerIT exactly -- same seam (only
 * DecisionContextService mocked), same STUDENT_ID, same real
 * DecisionContextFactory-built context.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TutorPlanControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DecisionContextService decisionContextService;

    private final DecisionContextFactory contextFactory = new DecisionContextFactory();

    private static final long STUDENT_ID = 5151L;

    @BeforeEach
    void setUp() {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("tutor-plan-it-req-1");
        prediction.setConfidence(0.8);
        prediction.setMastery(0.65);
        prediction.setDifficulty(0.5);

        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMasteryTrend(0.2);
        profile.setPersistenceScore(0.6);

        SessionSnapshot session = new SessionSnapshot(88L, STUDENT_ID, TutoringSession.Status.ACTIVE, 2, 3, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(6L, "Recursion", true, null, List.of(), List.of());

        RawMaterials raw = new RawMaterials(STUDENT_ID, session, null, prediction, null, profile, null,
                kg, null, Map.of("hintUsage", 0.3), null);
        DecisionContext context = contextFactory.create(raw);

        when(decisionContextService.latestContextForStudent(STUDENT_ID)).thenReturn(Optional.of(context));
    }

    @Test
    void returnsAFullPlanCombiningAllFivePipelineStages() throws Exception {
        mockMvc.perform(post("/api/v1/tutor-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", STUDENT_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$.reasoning").exists())
                .andExpect(jsonPath("$.diagnosis").exists())
                .andExpect(jsonPath("$.strategy").exists())
                .andExpect(jsonPath("$.plan").exists())
                .andExpect(jsonPath("$.execution").exists())
                .andExpect(jsonPath("$.generatedAt").exists());
    }

    @Test
    void returns404WhenStudentHasNoDecisionContext() throws Exception {
        long unknownStudent = 777777L;
        mockMvc.perform(post("/api/v1/tutor-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("studentId", unknownStudent))))
                .andExpect(status().isNotFound());
    }
}
