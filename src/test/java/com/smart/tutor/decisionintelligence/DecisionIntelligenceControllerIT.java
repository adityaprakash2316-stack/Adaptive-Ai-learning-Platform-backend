package com.smart.tutor.decisionintelligence;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DecisionIntelligenceControllerIT {

    private static final long STUDENT_ID = 4242L;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DecisionContextService decisionContextService;

    @BeforeEach
    void setUp() {
        DecisionContext context = DecisionIntelligenceTestFixtures.contextFor(STUDENT_ID, 0.85, 0.8);
        when(decisionContextService.latestContextForStudent(STUDENT_ID)).thenReturn(Optional.of(context));
    }

    @Test
    void decideReturnsAChosenActionAndConfidence() throws Exception {
        mockMvc.perform(get("/api/v1/decision/intelligence/decide/{studentId}", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$.chosenAction").exists())
                .andExpect(jsonPath("$.confidence.score").exists());
    }

    @Test
    void commitPersistsAndHistoryIsRetrievable() throws Exception {
        mockMvc.perform(post("/api/v1/decision/intelligence/decide/{studentId}/commit", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decisionId").exists());

        mockMvc.perform(get("/api/v1/decision/intelligence/history/{studentId}", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(STUDENT_ID));
    }

    @Test
    void compareReturnsBaselineAndScenarios() throws Exception {
        String body = "[{\"name\":\"optimistic\",\"factorOverrides\":{\"masteryLevel\":0.99}}]";
        mockMvc.perform(post("/api/v1/decision/intelligence/compare/{studentId}", STUDENT_ID)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseline.scenarioName").value("baseline"))
                .andExpect(jsonPath("$.scenarios[0].scenarioName").value("optimistic"));
    }

    @Test
    void dashboardReturnsAggregateStats() throws Exception {
        mockMvc.perform(get("/api/v1/decision/intelligence/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decisionCount").exists());
    }
}
