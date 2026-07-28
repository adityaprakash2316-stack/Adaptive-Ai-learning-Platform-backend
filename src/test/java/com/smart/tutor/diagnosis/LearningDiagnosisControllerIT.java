package com.smart.tutor.diagnosis;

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
 * Learning Diagnosis Engine integration test (Chapter 9C).
 *
 * Boots the real Spring context (against an in-memory H2 database via
 * the {@code test} profile) and drives {@link
 * com.smart.tutor.controller.LearningDiagnosisController} end to end
 * through real beans: {@link LearningDiagnosisService} -&gt; {@link
 * LearningDiagnosisEngine} (real {@link LearningDiagnosisAnalyzer}/
 * {@link LearningDiagnosisFactory}) -&gt; real {@link
 * LearningDiagnosisHistoryService}/{@link LearningDiagnosisAuditService}/
 * {@link LearningDiagnosisMetrics} backed by real JPA repositories, and
 * the real {@link LearningDiagnosisMapper} -- plus the real {@link
 * com.smart.tutor.reasoning.ReasoningService} this chapter's {@code
 * /analyze} endpoint calls first to obtain the ReasoningResult it
 * diagnoses. Mirrors {@code ReasoningControllerIT}'s own structure and
 * single mocked seam.
 *
 * <p>Only {@link DecisionContextService} is mocked -- the same one seam
 * {@code ReasoningControllerIT} mocks, kept narrow so this test still
 * exercises everything Chapter 9B and 9C themselves own without also
 * standing up Chapter 9A's full student-data-gathering pipeline.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LearningDiagnosisControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DecisionContextService decisionContextService;

    private final DecisionContextFactory contextFactory = new DecisionContextFactory();

    private static final long STUDENT_ID = 5252L;

    @BeforeEach
    void setUp() {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setRequestId("it-diag-req-1");
        prediction.setConfidence(0.8);
        prediction.setMastery(0.65);
        prediction.setDifficulty(0.5);

        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMasteryTrend(0.2);
        profile.setPersistenceScore(0.6);

        SessionSnapshot session = new SessionSnapshot(88L, STUDENT_ID, TutoringSession.Status.ACTIVE, 2, 3, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(5L, "Fractions", true, null, List.of(), List.of());

        RawMaterials raw = new RawMaterials(STUDENT_ID, session, null, prediction, null, profile, null,
                kg, null, Map.of("hintUsage", 0.3), null);
        DecisionContext context = contextFactory.create(raw);

        when(decisionContextService.latestContextForStudent(STUDENT_ID)).thenReturn(Optional.of(context));
    }

    @Test
    void fullDiagnosisLifecycleAcrossAllFiveEndpoints() throws Exception {
        // 1. POST /analyze produces a LearningDiagnosisDTO and, via LearningDiagnosisService,
        // stores history + audit rows and records metrics -- all in one real call through the
        // whole stack (ReasoningService -> LearningDiagnosisService -> LearningDiagnosisEngine).
        mockMvc.perform(post("/api/v1/diagnosis/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AnalyzeBody(STUDENT_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$.sessionId").value(88))
                .andExpect(jsonPath("$.diagnosisId").exists())
                .andExpect(jsonPath("$.reasoningId").exists())
                .andExpect(jsonPath("$.learningStyle").exists())
                .andExpect(jsonPath("$.learningFoundation").exists())
                .andExpect(jsonPath("$.headline").exists());

        // 2. GET /history/{studentId} -- the row /analyze just wrote should be there.
        mockMvc.perform(get("/api/v1/diagnosis/history/{studentId}", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$[0].sessionId").value(88));

        // 3. GET /metrics -- live counters reflect the one successful diagnosis.
        mockMvc.perform(get("/api/v1/diagnosis/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDiagnoses").value(1))
                .andExpect(jsonPath("$.totalFailures").value(0));

        // 4. GET /statistics -- durable aggregate over Learning Diagnosis History reflects the
        // same row.
        mockMvc.perform(get("/api/v1/diagnosis/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDiagnoses").value(1));

        // 5. GET /audit?studentId=... -- the audit row /analyze wrote for this student.
        mockMvc.perform(get("/api/v1/diagnosis/audit").param("studentId", String.valueOf(STUDENT_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID));
    }

    @Test
    void analyzeReturns404ForStudentWithNoDecisionContext() throws Exception {
        long unknownStudent = 999998L;
        mockMvc.perform(post("/api/v1/diagnosis/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AnalyzeBody(unknownStudent))))
                .andExpect(status().isNotFound());
    }

    @Test
    void historyForUnknownStudentIsEmptyNotError() throws Exception {
        mockMvc.perform(get("/api/v1/diagnosis/history/{studentId}", 888887L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(0)));
    }

    @Test
    void auditWithNoParamsReturnsRecentRowsWithoutError() throws Exception {
        mockMvc.perform(get("/api/v1/diagnosis/audit"))
                .andExpect(status().isOk());
    }

    /** Minimal request body mirror of LearningDiagnosisAnalyzeRequest for this test's own JSON
     * serialization -- avoids depending on that class's setter-based shape here. */
    private record AnalyzeBody(Long studentId) {
    }
}
