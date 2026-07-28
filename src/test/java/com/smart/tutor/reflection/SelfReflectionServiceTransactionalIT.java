package com.smart.tutor.reflection;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.model.ReflectionAudit;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.repository.ReflectionAuditRepository;
import com.smart.tutor.repository.ReflectionHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Proves the {@code @Transactional} boundary added to
 * {@link SelfReflectionService#evaluate(Long)}: if the audit save fails
 * after the history save has already been issued, the whole write rolls
 * back together instead of leaving an orphaned {@code reflection_history}
 * row with no matching {@code reflection_audit} row.
 *
 * <p>The six upstream engines this chapter reads from ({@code preview()}
 * on analytics/personalization/recommendation/knowledgegap/difficulty/
 * learningpath) are mocked with real, validly-shaped fixture objects --
 * this test is about Reflection's own write atomicity, not re-testing
 * those engines. {@link ReflectionAuditRepository} is mocked to fail on
 * save; every other Reflection bean (context building, evaluators,
 * factory, {@link ReflectionHistoryService} against a real H2-backed
 * {@link ReflectionHistoryRepository}) is real.
 */
@SpringBootTest
@ActiveProfiles("test")
class SelfReflectionServiceTransactionalIT {

    private static final Long STUDENT_ID = 5150L;

    @Autowired
    private SelfReflectionService reflectionService;

    @Autowired
    private ReflectionHistoryRepository historyRepository;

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

    @MockBean
    private ReflectionAuditRepository auditRepository;

    @BeforeEach
    void setUp() {
        when(analyticsService.preview(STUDENT_ID)).thenReturn(ReflectionTestFixtures.analyticsReport(STUDENT_ID));
        when(personalizationService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.personalizationProfile(STUDENT_ID));
        when(recommendationService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.recommendationResult(STUDENT_ID, 0.6, 0.6));
        when(knowledgeGapService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.knowledgeGapReport(STUDENT_ID));
        when(difficultyAdaptationService.preview(STUDENT_ID)).thenReturn(
                ReflectionTestFixtures.difficultyProfile(STUDENT_ID,
                        com.smart.tutor.difficulty.DifficultyLevel.MODERATE, 0.6, 0.6));
        when(learningPathService.preview(STUDENT_ID)).thenReturn(
                ReflectionTestFixtures.learningPathResult(STUDENT_ID, java.util.List.of(), java.util.List.of()));
    }

    @Test
    void evaluateRollsBackHistorySaveWhenAuditSaveFails() {
        when(auditRepository.save(any(ReflectionAudit.class))).thenThrow(new RuntimeException("simulated audit failure"));

        assertThatThrownBy(() -> reflectionService.evaluate(STUDENT_ID))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("simulated audit failure");

        assertThat(historyRepository.findByStudentIdOrderByCreatedAtDesc(STUDENT_ID)).isEmpty();
    }

    @Test
    void evaluatePersistsBothHistoryAndAuditWhenNothingFails() {
        when(auditRepository.save(any(ReflectionAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReflectionReport report = reflectionService.evaluate(STUDENT_ID);

        assertThat(report.studentId()).isEqualTo(STUDENT_ID);
        assertThat(historyRepository.findByStudentIdOrderByCreatedAtDesc(STUDENT_ID)).hasSize(1);
    }
}
