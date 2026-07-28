package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.RecommendationHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.event.RecommendationCompletedEvent;
import com.smart.tutor.recommendation.event.RecommendationEventPublisher;
import com.smart.tutor.recommendation.event.RecommendationGeneratedEvent;
import com.smart.tutor.recommendation.event.RecommendationStartedEvent;
import com.smart.tutor.recommendation.event.RecommendationStoredEvent;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class RecommendationService {

    private final RecommendationEngine engine;
    private final RecommendationFactory factory;
    private final RecommendationHistoryService historyService;
    private final RecommendationAuditService auditService;
    private final RecommendationMetrics metrics;
    private final RecommendationEventPublisher eventPublisher;
    private final LearningAnalyticsService analyticsService;
    private final PersonalizationService personalizationService;

    private final StudentLearningProfileRepository profileRepository;
    private final TutorHistoryRepository tutorHistoryRepository;
    private final InteractionHistoryRepository interactionHistoryRepository;
    private final FeedbackHistoryRepository feedbackHistoryRepository;
    private final AdaptationHistoryRepository adaptationHistoryRepository;

    public RecommendationService(RecommendationEngine engine,
                                  RecommendationFactory factory,
                                  RecommendationHistoryService historyService,
                                  RecommendationAuditService auditService,
                                  RecommendationMetrics metrics,
                                  RecommendationEventPublisher eventPublisher,
                                  LearningAnalyticsService analyticsService,
                                  PersonalizationService personalizationService,
                                  StudentLearningProfileRepository profileRepository,
                                  TutorHistoryRepository tutorHistoryRepository,
                                  InteractionHistoryRepository interactionHistoryRepository,
                                  FeedbackHistoryRepository feedbackHistoryRepository,
                                  AdaptationHistoryRepository adaptationHistoryRepository) {
        this.engine = engine;
        this.factory = factory;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metrics = metrics;
        this.eventPublisher = eventPublisher;
        this.analyticsService = analyticsService;
        this.personalizationService = personalizationService;
        this.profileRepository = profileRepository;
        this.tutorHistoryRepository = tutorHistoryRepository;
        this.interactionHistoryRepository = interactionHistoryRepository;
        this.feedbackHistoryRepository = feedbackHistoryRepository;
        this.adaptationHistoryRepository = adaptationHistoryRepository;
    }

    public RecommendationResult generate(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        eventPublisher.publishStarted(new RecommendationStartedEvent(studentId));

        RecommendationContext context = buildContext(studentId);
        RecommendationEngine.Outcome outcome = engine.generate(context);
        RecommendationResult result = factory.build(studentId, context, outcome);

        int itemCount = result.recommendedTopics().size() + result.recommendedPractice().size()
                + result.recommendedRevision().size() + result.recommendedResources().size();
        eventPublisher.publishGenerated(new RecommendationGeneratedEvent(result.recommendationId(), studentId,
                itemCount));

        historyService.record(result);
        auditService.record(result.recommendationId(), context, outcome.profile());

        eventPublisher.publishStored(new RecommendationStoredEvent(result.recommendationId(), studentId));

        metrics.recordRecommendationGenerated(outcome.profile());

        eventPublisher.publishCompleted(new RecommendationCompletedEvent(result.recommendationId(), studentId));

        return result;
    }

    public RecommendationResult preview(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        RecommendationContext context = buildContext(studentId);
        RecommendationEngine.Outcome outcome = engine.generate(context);
        return factory.build(studentId, context, outcome);
    }

    public List<RecommendationHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    private RecommendationContext buildContext(Long studentId) {
        LearningAnalyticsReport analyticsReport = analyticsService.preview(studentId);
        PersonalizationProfile personalizationProfile = personalizationService.preview(studentId);

        StudentLearningProfile profile = profileRepository.findByStudentId(studentId).orElse(null);
        List<TutorHistory> tutorHistory = tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<InteractionHistory> interactionHistory =
                interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<FeedbackHistory> feedbackHistory = feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<AdaptationHistory> adaptationHistory =
                adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        return RecommendationContext.from(studentId, analyticsReport, personalizationProfile, profile, tutorHistory,
                interactionHistory, feedbackHistory, adaptationHistory);
    }
}
