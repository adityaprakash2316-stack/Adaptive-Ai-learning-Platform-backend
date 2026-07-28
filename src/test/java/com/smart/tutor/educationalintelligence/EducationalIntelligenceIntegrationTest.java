package com.smart.tutor.educationalintelligence;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.educationalintelligence.dto.EducationalIntelligenceDTO;
import com.smart.tutor.educationalintelligence.entity.EducationalIntelligenceHistory;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.history.EducationalIntelligenceHistoryService;
import com.smart.tutor.educationalintelligence.mapper.EducationalIntelligenceMapper;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSnapshot;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.repository.EducationalIntelligenceHistoryRepository;
import com.smart.tutor.educationalintelligence.service.EducationalIntelligenceBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.reflection.SelfReflectionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Wires the real gateway -> validator -> policy -> factory -> history -> mapper pipeline together
 * (only the seven upstream engine services and the JPA repository are stand-ins), exercising the
 * whole Phase 5 Educational Intelligence Integration Engine exactly the way the service layer
 * does, end to end.
 */
@ExtendWith(MockitoExtension.class)
class EducationalIntelligenceIntegrationTest {

    @Mock
    private LearningAnalyticsService analyticsService;
    @Mock
    private PersonalizationService personalizationService;
    @Mock
    private KnowledgeGapService knowledgeGapService;
    @Mock
    private RecommendationService recommendationService;
    @Mock
    private DifficultyAdaptationService difficultyAdaptationService;
    @Mock
    private GoalLearningPathService learningPathService;
    @Mock
    private SelfReflectionService reflectionService;
    @Mock
    private EducationalIntelligenceHistoryRepository repository;

    @Test
    void fullPipelineProducesAConsistentPersistedAndMappedProfile() {
        Long studentId = 77L;
        when(analyticsService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.analyticsReport(studentId, 0.7));
        when(personalizationService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.personalizationProfile(studentId, 0.7));
        when(knowledgeGapService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.knowledgeGapReport(studentId, 0.3, 0.7));
        when(recommendationService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.recommendationResult(studentId, 0.7, 0.7));
        when(difficultyAdaptationService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.difficultyProfile(studentId, 0.7, 0.7));
        when(learningPathService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.learningPathResult(studentId));
        when(reflectionService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.reflectionReport(studentId, 0.7, 0.7));

        EducationalIntelligenceBuilder contextBuilder = new EducationalIntelligenceBuilder(analyticsService,
                personalizationService, knowledgeGapService, recommendationService, difficultyAdaptationService,
                learningPathService, reflectionService);
        EducationalIntelligenceFactory factory = new EducationalIntelligenceFactory(
                new EducationalIntelligenceValidator(),
                new EducationalProfileBuilder(new EducationalIntelligencePolicy()),
                new EducationalSummaryBuilder());
        EducationalIntelligenceHistoryService historyService = new EducationalIntelligenceHistoryService(repository);
        EducationalIntelligenceMapper mapper = new EducationalIntelligenceMapper();

        List<EducationalIntelligenceHistory> savedRows = new ArrayList<>();
        when(repository.save(org.mockito.ArgumentMatchers.any(EducationalIntelligenceHistory.class)))
                .thenAnswer(invocation -> {
                    EducationalIntelligenceHistory row = invocation.getArgument(0);
                    savedRows.add(row);
                    return row;
                });
        when(repository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenAnswer(invocation -> savedRows);

        EducationalIntelligenceContext context = contextBuilder.buildContext(studentId);
        EducationalIntelligenceProfile profile = factory.build(studentId, context);
        historyService.record(profile);

        assertThat(profile.studentId()).isEqualTo(studentId);
        assertThat(profile.educationalScore().value()).isBetween(0.0, 1.0);

        List<EducationalIntelligenceSnapshot> history = historyService.forStudent(studentId);
        assertThat(history).hasSize(1);
        assertThat(history.get(0).profileId()).isEqualTo(profile.profileId());

        EducationalIntelligenceDTO dto = mapper.toDto(profile);
        assertThat(dto.studentId()).isEqualTo(studentId);
        assertThat(dto.educationalScoreBand()).isEqualTo(profile.educationalScore().band());
    }
}
