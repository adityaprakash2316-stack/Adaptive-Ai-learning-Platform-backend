package com.smart.tutor.identity;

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

/**
 * Drives POST /api/auth/register, POST /api/auth/login and GET /api/auth/me
 * through the real Spring context (H2 in-memory DB via the "test" profile --
 * see application-test.yml) with no mocks: real SecurityFilterChain, real
 * BCryptPasswordEncoder, real JwtService, real UserRepository.
 *
 * Also asserts that a pre-existing, unrelated controller
 * (ConceptController's GET /api/concepts) is still reachable without a
 * token -- the concrete check that adding Spring Security did not lock any
 * pre-existing route behind login.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerThenLoginThenMeRoundTrip() throws Exception {
        Map<String, Object> registerBody = Map.of(
                "email", "auth-it@example.com",
                "password", "changeme123",
                "firstName", "Test",
                "lastName", "User",
                "role", "STUDENT"
        );

        // 1. Register creates the user and returns a usable token immediately.
        String registerResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user.email").value("auth-it@example.com"))
                .andReturn().getResponse().getContentAsString();

        // 2. Login with the same credentials returns a fresh token.
        Map<String, Object> loginBody = Map.of(
                "email", "auth-it@example.com",
                "password", "changeme123"
        );
        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user.email").value("auth-it@example.com"))
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(loginResponse).get("token").asText();

        // 3. /me works with the token from login...
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("auth-it@example.com"));

        // ...and is rejected without one.
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        org.junit.jupiter.api.Assertions.assertNotNull(registerResponse);
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        Map<String, Object> registerBody = Map.of(
                "email", "wrongpass-it@example.com",
                "password", "correctpassword",
                "firstName", "Test",
                "lastName", "User",
                "role", "STUDENT"
        );
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody)))
                .andExpect(status().isCreated());

        Map<String, Object> loginBody = Map.of(
                "email", "wrongpass-it@example.com",
                "password", "totally-wrong"
        );
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginBody)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void registeringTheSameEmailTwiceReturns409() throws Exception {
        Map<String, Object> registerBody = Map.of(
                "email", "dupe-it@example.com",
                "password", "changeme123",
                "firstName", "Test",
                "lastName", "User",
                "role", "STUDENT"
        );
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBody)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_REGISTERED"));
    }

    @Test
    void preExistingConceptsEndpointStillWorksWithoutAToken() throws Exception {
        // Guards against a regression where adding Spring Security accidentally
        // locks pre-existing, previously-public controllers behind login.
        mockMvc.perform(get("/api/concepts"))
                .andExpect(status().isOk());
    }
}
