package com.smart.tutor.educationalintelligence.service.impl;

import com.smart.tutor.educationalintelligence.config.EducationalIntelligenceConfig;
import com.smart.tutor.educationalintelligence.events.EducationalIntelligenceEventPublisher;
import com.smart.tutor.educationalintelligence.events.EducationalProfileCreatedEvent;
import com.smart.tutor.educationalintelligence.events.EducationalProfileUpdatedEvent;
import com.smart.tutor.educationalintelligence.events.EducationalSummaryGeneratedEvent;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.history.EducationalIntelligenceHistoryService;
import com.smart.tutor.educationalintelligence.metrics.EducationalIntelligenceMetrics;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSnapshot;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSummary;
import com.smart.tutor.educationalintelligence.service.EducationalIntelligenceBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalIntelligenceService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EducationalIntelligenceServiceImpl implements EducationalIntelligenceService {

    private final EducationalIntelligenceBuilder contextBuilder;
    private final EducationalIntelligenceFactory factory;
    private final EducationalIntelligenceHistoryService historyService;
    private final EducationalIntelligenceMetrics metrics;
    private final EducationalIntelligenceEventPublisher eventPublisher;

    public EducationalIntelligenceServiceImpl(EducationalIntelligenceBuilder contextBuilder,
                                               EducationalIntelligenceFactory factory,
                                               EducationalIntelligenceHistoryService historyService,
                                               EducationalIntelligenceMetrics metrics,
                                               EducationalIntelligenceEventPublisher eventPublisher) {
        this.contextBuilder = contextBuilder;
        this.factory = factory;
        this.historyService = historyService;
        this.metrics = metrics;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = EducationalIntelligenceConfig.PROFILE_CACHE, key = "#studentId")
    public EducationalIntelligenceProfile build(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");

        boolean firstForStudent = !historyService.hasHistory(studentId);
        Optional<EducationalIntelligenceSnapshot> previous = historyService.latestForStudent(studentId);

        EducationalIntelligenceProfile profile = compute(studentId);

        historyService.record(profile);
        metrics.recordProfileBuilt(profile, firstForStudent);

        if (firstForStudent) {
            eventPublisher.publishCreated(new EducationalProfileCreatedEvent(profile.profileId(), studentId,
                    profile.educationalScore().value()));
        } else {
            double previousScore = previous.map(EducationalIntelligenceSnapshot::educationalScoreValue)
                    .orElse(0.0);
            eventPublisher.publishUpdated(new EducationalProfileUpdatedEvent(profile.profileId(), studentId,
                    profile.educationalScore().value(), previousScore));
        }

        eventPublisher.publishSummaryGenerated(new EducationalSummaryGeneratedEvent(profile.profileId(), studentId,
                profile.profileSummary().highlights().size()));

        return profile;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = EducationalIntelligenceConfig.PROFILE_CACHE, key = "#studentId")
    public EducationalIntelligenceProfile preview(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        return compute(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EducationalIntelligenceSnapshot> historyForStudent(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        return historyService.forStudent(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public EducationalIntelligenceSummary summaryForStudent(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        return compute(studentId).profileSummary();
    }

    private EducationalIntelligenceProfile compute(Long studentId) {
        EducationalIntelligenceContext context = contextBuilder.buildContext(studentId);
        return factory.build(studentId, context);
    }
}
