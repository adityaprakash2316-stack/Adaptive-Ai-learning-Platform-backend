package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.PersonalizationHistory;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.event.PersonalizationCompletedEvent;
import com.smart.tutor.personalization.event.PersonalizationEventPublisher;
import com.smart.tutor.personalization.event.PersonalizationProfileGeneratedEvent;
import com.smart.tutor.personalization.event.PersonalizationStartedEvent;
import com.smart.tutor.personalization.event.PersonalizationStoredEvent;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
import com.smart.tutor.repository.StudentBehaviorRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class PersonalizationService {

    private final PersonalizationEngine engine;
    private final PersonalizationFactory factory;
    private final PersonalizationHistoryService historyService;
    private final PersonalizationAuditService auditService;
    private final PersonalizationMetrics metrics;
    private final PersonalizationEventPublisher eventPublisher;
    private final LearningAnalyticsService analyticsService;
    private final StudyPatternAnalyzer studyPatternAnalyzer;

    private final StudentLearningProfileRepository profileRepository;
    private final TutorHistoryRepository tutorHistoryRepository;
    private final InteractionHistoryRepository interactionHistoryRepository;
    private final FeedbackHistoryRepository feedbackHistoryRepository;
    private final AdaptationHistoryRepository adaptationHistoryRepository;
    private final StudentBehaviorRepository behaviorRepository;

    public PersonalizationService(PersonalizationEngine engine,
                                   PersonalizationFactory factory,
                                   PersonalizationHistoryService historyService,
                                   PersonalizationAuditService auditService,
                                   PersonalizationMetrics metrics,
                                   PersonalizationEventPublisher eventPublisher,
                                   LearningAnalyticsService analyticsService,
                                   StudyPatternAnalyzer studyPatternAnalyzer,
                                   StudentLearningProfileRepository profileRepository,
                                   TutorHistoryRepository tutorHistoryRepository,
                                   InteractionHistoryRepository interactionHistoryRepository,
                                   FeedbackHistoryRepository feedbackHistoryRepository,
                                   AdaptationHistoryRepository adaptationHistoryRepository,
                                   StudentBehaviorRepository behaviorRepository) {
        this.engine = engine;
        this.factory = factory;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metrics = metrics;
        this.eventPublisher = eventPublisher;
        this.analyticsService = analyticsService;
        this.studyPatternAnalyzer = studyPatternAnalyzer;
        this.profileRepository = profileRepository;
        this.tutorHistoryRepository = tutorHistoryRepository;
        this.interactionHistoryRepository = interactionHistoryRepository;
        this.feedbackHistoryRepository = feedbackHistoryRepository;
        this.adaptationHistoryRepository = adaptationHistoryRepository;
        this.behaviorRepository = behaviorRepository;
    }

    public PersonalizationProfile generate(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        eventPublisher.publishStarted(new PersonalizationStartedEvent(studentId));

        PersonalizationContext context = buildContext(studentId);
        PersonalizationEngine.Outcome outcome = engine.generate(context);
        PersonalizationProfile profile = factory.build(studentId, context, outcome);

        eventPublisher.publishProfileGenerated(new PersonalizationProfileGeneratedEvent(profile.profileId(),
                studentId, profile.preferences().size()));

        historyService.record(profile);
        auditService.record(profile.profileId(), context, outcome.result());

        eventPublisher.publishStored(new PersonalizationStoredEvent(profile.profileId(), studentId));

        metrics.recordProfileGenerated(outcome.result());

        eventPublisher.publishCompleted(new PersonalizationCompletedEvent(profile.profileId(), studentId));

        return profile;
    }

    public PersonalizationProfile preview(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        PersonalizationContext context = buildContext(studentId);
        PersonalizationEngine.Outcome outcome = engine.generate(context);
        return factory.build(studentId, context, outcome);
    }

    public List<PersonalizationHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    public StudyPatternAnalyzer.Result patternsForStudent(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        PersonalizationContext context = buildContext(studentId);
        return studyPatternAnalyzer.analyze(context);
    }

    private PersonalizationContext buildContext(Long studentId) {
        LearningAnalyticsReport analyticsReport = analyticsService.preview(studentId);

        StudentLearningProfile profile = profileRepository.findByStudentId(studentId).orElse(null);
        List<TutorHistory> tutorHistory = tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<InteractionHistory> interactionHistory =
                interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<FeedbackHistory> feedbackHistory = feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<AdaptationHistory> adaptationHistory =
                adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<StudentBehavior> behaviorHistory = behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId);

        return PersonalizationContext.from(studentId, analyticsReport, profile, tutorHistory, interactionHistory,
                feedbackHistory, adaptationHistory, behaviorHistory);
    }
}
