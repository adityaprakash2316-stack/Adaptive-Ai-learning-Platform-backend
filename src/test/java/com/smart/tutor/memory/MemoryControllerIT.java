package com.smart.tutor.memory;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MemoryControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final long STUDENT_ID = 9191L;

    @Test
    void recordThenHistoryThenResumeRoundTrip() throws Exception {
        record(Map.of("studentId", STUDENT_ID, "eventType", "TOPIC_TAUGHT", "summary", "Binary Trees"));
        record(Map.of("studentId", STUDENT_ID, "eventType", "WEAK_AREA_IDENTIFIED", "summary", "Tree balancing"));
        record(Map.of("studentId", STUDENT_ID, "eventType", "ACHIEVEMENT", "summary", "Solved 10 problems in a row"));

        mockMvc.perform(get("/api/v1/memory/{studentId}", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.totalElements").value(3));

        mockMvc.perform(get("/api/v1/memory/{studentId}/resume", STUDENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(STUDENT_ID))
                .andExpect(jsonPath("$.lastTopicTaught").value("Binary Trees"))
                .andExpect(jsonPath("$.weakAreas[0]").value("Tree balancing"))
                .andExpect(jsonPath("$.recentAchievements[0]").value("Solved 10 problems in a row"))
                .andExpect(jsonPath("$.totalMemoryEntries").value(3));
    }

    @Test
    void resumeReturns404ForStudentWithNoMemory() throws Exception {
        mockMvc.perform(get("/api/v1/memory/{studentId}/resume", 55555L))
                .andExpect(status().isNotFound());
    }

    private void record(Map<String, Object> body) throws Exception {
        mockMvc.perform(post("/api/v1/memory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }
}
