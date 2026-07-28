package com.smart.tutor.reasoning;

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
 * Reasoning Engine integration test (Chapter 9B).
 *
 * Boots the real Spring context (against an in-memory H2 database via
 * the {@code test} profile -- see {@code application-test.yml}) and
 * drives {@link com.smart.tutor.controller.ReasoningController} end to
 * end through real beans: {@link ReasoningService} -&gt; {@link
 * ReasoningEngine} (real {@link ReasoningAnalyzer}/{@link
 * ReasoningFactory}) -&gt; real {@link ReasoningHistoryService}/{@link
 * ReasoningAuditService}/{@link ReasoningMetrics} backed by real JPA
 * repositories, and the real {@link ReasoningMapper}.
 *
 * <p>Only {@link DecisionContextService} is mocked -- exactly one seam,
 * kept as narrow as possible: this test still exercises everything
 * Chapter 9B itself owns, without needing to also stand up Chapter 9A's
 * full student-data-gathering pipeline (Behavior Intelligence, Memory,
 * Feature Store, etc.) just to obtain a DecisionContext to reason over.
 * The DecisionContext handed back by the mock is built with the real
 * {@link DecisionContextFactory}, so it is a genuine, correctly-shaped
 * DecisionContext -- only how it was obtained is faked, not its
 * content.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReasoningControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DecisionContextService decisionContextService;

    private final DecisionContextFactory contextFactory = new DecisionContextFactory();

    private static final long STUDENT_ID = 4242L;

    @BeforeEach
    void setUp() {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("it-req-1");
        prediction.setConfidence(0.8);
        prediction.setMastery(0.65);
        prediction.setDifficulty(0.5);

        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMasteryTrend(0.2);
        profile.setPersistenceScore(0.6);

        SessionSnapshot session = new SessionSnapshot(77L, STUDENT_ID, TutoringSession.Status.ACTIVE, 2, 3, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(5L, "Fractions", true, null, List.of(), List.of());

        RawMaterials raw = new RawMaterials(STUDENT_ID, session, null, prediction, null, profile, null,
                kg, null, Map.of("hintUsage", 0.3), null);
        DecisionContext context = contextFactory.create(raw);

        when(decisionContextService.latestContextForStudent(STUDENT_ID)).thenReturn(Optional.of(context));
    }

    @Test
    void fullReasoningLifecycleAcrossAllFiveEndpoints() throws Exception {
        // 1. POST /analyze produces a ReasoningDTO and, via ReasoningService, stores history +
        // audit rows and records metrics -- all in one real call through the whole stack.
        mockMvc.perform(post("/api/v1/reasoning/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AnalyzeBody(STUDENT_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$.sessionId").value(77))
                .andExpect(jsonPath("$.reasoningId").exists())
                .andExpect(jsonPath("$.currentLearningState").exists())
                .andExpect(jsonPath("$.headline").exists());

        // 2. GET /history/{studentId} -- the row /analyze just wrote should be there.
        mockMvc.perform(get("/api/v1/reasoning/history/{studentId}", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$[0].sessionId").value(77));

        // 3. GET /metrics -- live counters reflect the one successful analysis.
        mockMvc.perform(get("/api/v1/reasoning/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAnalyses").value(1))
                .andExpect(jsonPath("$.totalFailures").value(0));

        // 4. GET /statistics -- durable aggregate over Reasoning History reflects the same row.
        mockMvc.perform(get("/api/v1/reasoning/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReasoningResults").value(1));

        // 5. GET /audit?studentId=... -- the audit row /analyze wrote for this student.
        mockMvc.perform(get("/api/v1/reasoning/audit").param("studentId", String.valueOf(STUDENT_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID));
    }

    @Test
    void analyzeReturns404ForStudentWithNoDecisionContext() throws Exception {
        long unknownStudent = 999999L;
        mockMvc.perform(post("/api/v1/reasoning/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AnalyzeBody(unknownStudent))))
                .andExpect(status().isNotFound());
    }

    @Test
    void historyForUnknownStudentIsEmptyNotError() throws Exception {
        mockMvc.perform(get("/api/v1/reasoning/history/{studentId}", 888888L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(0)));
    }

    @Test
    void auditWithNoParamsReturnsRecentRowsWithoutError() throws Exception {
        mockMvc.perform(get("/api/v1/reasoning/audit"))
                .andExpect(status().isOk());
    }

    /** Minimal request body mirror of ReasoningAnalyzeRequest for this test's own JSON
     * serialization -- avoids depending on that class's setter-based shape here. */
    private record AnalyzeBody(Long studentId) {
    }
}
