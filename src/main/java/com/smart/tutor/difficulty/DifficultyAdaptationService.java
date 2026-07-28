package com.smart.tutor.difficulty;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.event.DifficultyCalculatedEvent;
import com.smart.tutor.difficulty.event.DifficultyCompletedEvent;
import com.smart.tutor.difficulty.event.DifficultyEvaluationStartedEvent;
import com.smart.tutor.difficulty.event.DifficultyEventPublisher;
import com.smart.tutor.difficulty.event.DifficultyStoredEvent;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class DifficultyAdaptationService {

    private final DifficultyAdaptationEngine engine;
    private final DifficultyFactory factory;
    private final DifficultyHistoryService historyService;
    private final DifficultyAuditService auditService;
    private final DifficultyMetrics metrics;
    private final DifficultyEventPublisher eventPublisher;
    private final LearningAnalyticsService analyticsService;
    private final PersonalizationService personalizationService;
    private final RecommendationService recommendationService;
    private final KnowledgeGapService knowledgeGapService;

    private final StudentLearningProfileRepository profileRepository;
    private final TutorHistoryRepository tutorHistoryRepository;
    private final InteractionHistoryRepository interactionHistoryRepository;
    private final FeedbackHistoryRepository feedbackHistoryRepository;
    private final AdaptationHistoryRepository adaptationHistoryRepository;

    public DifficultyAdaptationService(DifficultyAdaptationEngine engine,
                                        DifficultyFactory factory,
                                        DifficultyHistoryService historyService,
                                        DifficultyAuditService auditService,
                                        DifficultyMetrics metrics,
                                        DifficultyEventPublisher eventPublisher,
                                        LearningAnalyticsService analyticsService,
                                        PersonalizationService personalizationService,
                                        RecommendationService recommendationService,
                                        KnowledgeGapService knowledgeGapService,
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
        this.recommendationService = recommendationService;
        this.knowledgeGapService = knowledgeGapService;
        this.profileRepository = profileRepository;
        this.tutorHistoryRepository = tutorHistoryRepository;
        this.interactionHistoryRepository = interactionHistoryRepository;
        this.feedbackHistoryRepository = feedbackHistoryRepository;
        this.adaptationHistoryRepository = adaptationHistoryRepository;
    }

    public DifficultyProfile evaluate(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        eventPublisher.publishStarted(new DifficultyEvaluationStartedEvent(studentId));

        DifficultyContext context = buildContext(studentId);
        DifficultyResult result = engine.adapt(context);
        DifficultyProfile profile = factory.build(studentId, context, result);

        eventPublisher.publishCalculated(new DifficultyCalculatedEvent(profile.difficultyId(), studentId,
                profile.recommendedDifficulty().name()));

        historyService.record(profile);
        auditService.record(profile.difficultyId(), context, result.recommendation());

        eventPublisher.publishStored(new DifficultyStoredEvent(profile.difficultyId(), studentId));

        metrics.recordProfileGenerated(result.recommendation());

        eventPublisher.publishCompleted(new DifficultyCompletedEvent(profile.difficultyId(), studentId));

        return profile;
    }

    public DifficultyProfile preview(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        DifficultyContext context = buildContext(studentId);
        DifficultyResult result = engine.adapt(context);
        return factory.build(studentId, context, result);
    }

    public List<DifficultyHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    private DifficultyContext buildContext(Long studentId) {
        LearningAnalyticsReport analyticsReport = analyticsService.preview(studentId);
        PersonalizationProfile personalizationProfile = personalizationService.preview(studentId);
        RecommendationResult recommendationResult = recommendationService.preview(studentId);
        KnowledgeGapReport knowledgeGapReport = knowledgeGapService.preview(studentId);

        StudentLearningProfile profile = profileRepository.findByStudentId(studentId).orElse(null);
        List<TutorHistory> tutorHistory = tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<InteractionHistory> interactionHistory =
                interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<FeedbackHistory> feedbackHistory = feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<AdaptationHistory> adaptationHistory =
                adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        return DifficultyContext.from(studentId, analyticsReport, personalizationProfile, recommendationResult,
                knowledgeGapReport, profile, tutorHistory, interactionHistory, feedbackHistory, adaptationHistory);
    }
}
