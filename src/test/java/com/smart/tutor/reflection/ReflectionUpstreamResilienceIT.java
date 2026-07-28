package com.smart.tutor.reflection;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Proves the resilience wiring added around {@link ReflectionUpstreamGateway}
 * actually bounds the wait, instead of just asserting the annotations are
 * present. {@code personalizationService.preview(...)} is made to block for
 * far longer than the configured 3s {@code TimeLimiter} timeout; this test
 * asserts the whole call still fails -- via the real
 * {@code reflectionUpstream} TimeLimiter/CircuitBreaker/Retry chain
 * configured in application.yml -- well before the call would otherwise
 * have returned, and that the failure surfaces as
 * {@link ReflectionUpstreamUnavailableException} rather than a raw
 * {@link java.util.concurrent.TimeoutException} or an indefinite hang.
 */
@SpringBootTest
@ActiveProfiles("test")
class ReflectionUpstreamResilienceIT {

    private static final Long STUDENT_ID = 7070L;

    /** Configured timeout (3s) + one retry wait (200ms) + a second timeout
     * attempt (3s), plus generous margin for CI scheduling jitter. */
    private static final Duration MAX_ACCEPTABLE_WAIT = Duration.ofSeconds(9);

    @Autowired
    private SelfReflectionService reflectionService;

    @MockBean
    private LearningAnalyticsService analyticsService;

    @MockBean
    private PersonalizationService personalizationService;

    @MockBean
    private RecommendationService recommendationService;

    @MockBean
    private KnowledgeGapService knowledgeGapService;

    @MockBean
    private DifficultyAdaptationService difficultyAdaptationService;

    @MockBean
    private GoalLearningPathService learningPathService;

    @BeforeEach
    void setUp() {
        when(analyticsService.preview(STUDENT_ID)).thenReturn(ReflectionTestFixtures.analyticsReport(STUDENT_ID));
        when(recommendationService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.recommendationResult(STUDENT_ID, 0.6, 0.6));
        when(knowledgeGapService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.knowledgeGapReport(STUDENT_ID));
        when(difficultyAdaptationService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.difficultyProfile(STUDENT_ID, DifficultyLevel.MODERATE, 0.6, 0.6));
        when(learningPathService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.learningPathResult(STUDENT_ID, List.of(), List.of()));

        // Simulates a hung downstream call (e.g. a stuck query) far past the configured timeout.
        when(personalizationService.preview(STUDENT_ID)).thenAnswer(invocation -> {
            Thread.sleep(30_000);
            return ReflectionTestFixtures.personalizationProfile(STUDENT_ID);
        });
    }

    @Test
    void previewFailsFastWithUpstreamUnavailableInsteadOfHangingOnASlowCall() {
        Instant start = Instant.now();

        assertThatThrownBy(() -> reflectionService.preview(STUDENT_ID))
                .isInstanceOf(ReflectionUpstreamUnavailableException.class)
                .hasFieldOrPropertyWithValue("upstreamEngine", "personalization")
                .hasFieldOrPropertyWithValue("studentId", STUDENT_ID);

        Duration elapsed = Duration.between(start, Instant.now());
        assertThat(elapsed).isLessThan(MAX_ACCEPTABLE_WAIT);
    }
}
