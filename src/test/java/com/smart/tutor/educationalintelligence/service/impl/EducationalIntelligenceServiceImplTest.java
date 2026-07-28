package com.smart.tutor.educationalintelligence.service.impl;

import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.events.EducationalIntelligenceEventPublisher;
import com.smart.tutor.educationalintelligence.events.EducationalProfileCreatedEvent;
import com.smart.tutor.educationalintelligence.events.EducationalProfileUpdatedEvent;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.history.EducationalIntelligenceHistoryService;
import com.smart.tutor.educationalintelligence.metrics.EducationalIntelligenceMetrics;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSnapshot;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.service.EducationalIntelligenceBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EducationalIntelligenceServiceImplTest {

    @Mock
    private EducationalIntelligenceBuilder contextBuilder;

    @Mock
    private EducationalIntelligenceHistoryService historyService;

    @Mock
    private EducationalIntelligenceEventPublisher eventPublisher;

    private EducationalIntelligenceMetrics metrics;
    private EducationalIntelligenceFactory factory;
    private EducationalIntelligenceServiceImpl service;

    @BeforeEach
    void setUp() {
        metrics = new EducationalIntelligenceMetrics(new SimpleMeterRegistry());
        factory = new EducationalIntelligenceFactory(
                new EducationalIntelligenceValidator(),
                new EducationalProfileBuilder(new EducationalIntelligencePolicy()),
                new EducationalSummaryBuilder());
        service = new EducationalIntelligenceServiceImpl(contextBuilder, factory, historyService, metrics,
                eventPublisher);
    }

    @Test
    void buildPersistsAndPublishesCreatedEventForAFirstTimeStudent() {
        Long studentId = 11L;
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        when(contextBuilder.buildContext(studentId)).thenReturn(context);
        when(historyService.hasHistory(studentId)).thenReturn(false);
        when(historyService.latestForStudent(studentId)).thenReturn(Optional.empty());

        EducationalIntelligenceProfile profile = service.build(studentId);

        assertThat(profile.studentId()).isEqualTo(studentId);
        verify(historyService).record(profile);
        verify(eventPublisher).publishCreated(new EducationalProfileCreatedEvent(profile.profileId(), studentId,
                profile.educationalScore().value()));
        assertThat(metrics.snapshot().totalProfilesCreated()).isEqualTo(1);
    }

    @Test
    void buildPublishesUpdatedEventForAStudentWithExistingHistory() {
        Long studentId = 12L;
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        when(contextBuilder.buildContext(studentId)).thenReturn(context);
        when(historyService.hasHistory(studentId)).thenReturn(true);
        when(historyService.latestForStudent(studentId)).thenReturn(Optional.of(
                new EducationalIntelligenceSnapshot("profile-old", studentId, 0.4,
                        com.smart.tutor.educationalintelligence.model.EducationalScore.Band.LOW,
                        com.smart.tutor.educationalintelligence.model.LearningReadiness.DEVELOPING, "a", "p", "k",
                        "r", "d", "l", "f", 0.5, "old headline", List.of(), java.time.LocalDateTime.now())));

        EducationalIntelligenceProfile profile = service.build(studentId);

        verify(eventPublisher).publishUpdated(new EducationalProfileUpdatedEvent(profile.profileId(), studentId,
                profile.educationalScore().value(), 0.4));
        assertThat(metrics.snapshot().totalProfilesUpdated()).isEqualTo(1);
    }

    @Test
    void previewNeverPersistsOrPublishesEvents() {
        Long studentId = 13L;
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        when(contextBuilder.buildContext(studentId)).thenReturn(context);

        EducationalIntelligenceProfile profile = service.preview(studentId);

        assertThat(profile.studentId()).isEqualTo(studentId);
        verify(historyService, org.mockito.Mockito.never()).record(profile);
        verify(eventPublisher, org.mockito.Mockito.never())
                .publishCreated(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void historyForStudentDelegatesToTheHistoryService() {
        Long studentId = 14L;
        when(historyService.forStudent(studentId)).thenReturn(List.of());

        assertThat(service.historyForStudent(studentId)).isEmpty();
        verify(historyService).forStudent(studentId);
    }
}
