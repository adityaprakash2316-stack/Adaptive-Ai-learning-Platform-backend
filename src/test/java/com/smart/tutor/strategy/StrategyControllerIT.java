package com.smart.tutor.strategy;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Strategy Selection Engine integration test (Chapter 9D).
 *
 * Boots the real Spring context (against an in-memory H2 database via
 * the {@code test} profile) and drives {@link
 * com.smart.tutor.controller.StrategyController} end to end through
 * real beans: {@link StrategySelectionService} -&gt; {@link
 * StrategySelectionEngine} (real {@link StrategyAnalyzer}/{@link
 * StrategySelector}/{@link StrategyFactory} plus every registered
 * {@link TeachingStrategy} bean) -&gt; real {@link
 * StrategyHistoryService}/{@link StrategyAuditService}/{@link
 * StrategyMetrics} backed by real JPA repositories, and the real {@link
 * StrategyMapper} -- plus the real {@link
 * com.smart.tutor.reasoning.ReasoningService} and {@link
 * com.smart.tutor.diagnosis.LearningDiagnosisService} this chapter's
 * {@code /select} endpoint calls first to obtain the
 * LearningDiagnosisResult it selects a strategy from. Mirrors {@code
 * LearningDiagnosisControllerIT}'s own structure and single mocked
 * seam.
 *
 * <p>Only {@link DecisionContextService} is mocked -- the same one seam
 * {@code LearningDiagnosisControllerIT} mocks, kept narrow so this test
 * still exercises everything Chapter 9B, 9C, and 9D themselves own
 * without also standing up Chapter 9A's full student-data-gathering
 * pipeline.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StrategyControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DecisionContextService decisionContextService;

    private final DecisionContextFactory contextFactory = new DecisionContextFactory();

    private static final long STUDENT_ID = 6363L;

    @BeforeEach
    void setUp() {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("it-strategy-req-1");
        prediction.setConfidence(0.8);
        prediction.setMastery(0.65);
        prediction.setDifficulty(0.5);

        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMasteryTrend(0.2);
        profile.setPersistenceScore(0.6);

        SessionSnapshot session = new SessionSnapshot(89L, STUDENT_ID, TutoringSession.Status.ACTIVE, 2, 3, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(5L, "Fractions", true, null, List.of(), List.of());

        RawMaterials raw = new RawMaterials(STUDENT_ID, session, null, prediction, null, profile, null,
                kg, null, Map.of("hintUsage", 0.3), null);
        DecisionContext context = contextFactory.create(raw);

        when(decisionContextService.latestContextForStudent(STUDENT_ID)).thenReturn(Optional.of(context));
    }

    @Test
    void fullStrategySelectionLifecycleAcrossAllFiveEndpoints() throws Exception {
        // 1. POST /select produces a StrategyDTO and, via StrategySelectionService, stores
        // history + audit rows and records metrics -- all in one real call through the whole
        // stack (ReasoningService -> LearningDiagnosisService -> StrategySelectionService ->
        // StrategySelectionEngine, with every registered TeachingStrategy bean evaluated).
        mockMvc.perform(post("/api/v1/strategy/select")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SelectBody(STUDENT_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$.sessionId").value(89))
                .andExpect(jsonPath("$.strategyId").exists())
                .andExpect(jsonPath("$.diagnosisId").exists())
                .andExpect(jsonPath("$.selectedStrategy").exists())
                .andExpect(jsonPath("$.headline").exists());

        // 2. GET /history/{studentId} -- the row /select just wrote should be there.
        mockMvc.perform(get("/api/v1/strategy/history/{studentId}", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$[0].sessionId").value(89));

        // 3. GET /metrics -- live counters reflect the one successful selection.
        mockMvc.perform(get("/api/v1/strategy/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSelections").value(1))
                .andExpect(jsonPath("$.totalFailures").value(0));

        // 4. GET /statistics -- durable aggregate over Strategy History reflects the same row.
        mockMvc.perform(get("/api/v1/strategy/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSelections").value(1));

        // 5. GET /audit?studentId=... -- the audit row /select wrote for this student.
        mockMvc.perform(get("/api/v1/strategy/audit").param("studentId", String.valueOf(STUDENT_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID));
    }

    @Test
    void selectReturns404ForStudentWithNoDecisionContext() throws Exception {
        long unknownStudent = 999997L;
        mockMvc.perform(post("/api/v1/strategy/select")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SelectBody(unknownStudent))))
                .andExpect(status().isNotFound());
    }

    @Test
    void historyForUnknownStudentIsEmptyNotError() throws Exception {
        mockMvc.perform(get("/api/v1/strategy/history/{studentId}", 888886L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(0)));
    }

    @Test
    void auditWithNoParamsReturnsRecentRowsWithoutError() throws Exception {
        mockMvc.perform(get("/api/v1/strategy/audit"))
                .andExpect(status().isOk());
    }

    /** Minimal request body mirror of StrategySelectRequest for this test's own JSON
     * serialization -- avoids depending on that class's setter-based shape here. */
    private record SelectBody(Long studentId) {
    }
}
