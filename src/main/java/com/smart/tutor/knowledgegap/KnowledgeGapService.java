package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.knowledgegap.event.KnowledgeGapCompletedEvent;
import com.smart.tutor.knowledgegap.event.KnowledgeGapDetectedEvent;
import com.smart.tutor.knowledgegap.event.KnowledgeGapDetectionStartedEvent;
import com.smart.tutor.knowledgegap.event.KnowledgeGapEventPublisher;
import com.smart.tutor.knowledgegap.event.KnowledgeGapStoredEvent;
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
public class KnowledgeGapService {

    private final KnowledgeGapEngine engine;
    private final KnowledgeGapFactory factory;
    private final KnowledgeGapHistoryService historyService;
    private final KnowledgeGapAuditService auditService;
    private final KnowledgeGapMetrics metrics;
    private final KnowledgeGapEventPublisher eventPublisher;
    private final LearningAnalyticsService analyticsService;
    private final PersonalizationService personalizationService;
    private final RecommendationService recommendationService;

    private final StudentLearningProfileRepository profileRepository;
    private final TutorHistoryRepository tutorHistoryRepository;
    private final InteractionHistoryRepository interactionHistoryRepository;
    private final FeedbackHistoryRepository feedbackHistoryRepository;
    private final AdaptationHistoryRepository adaptationHistoryRepository;

    public KnowledgeGapService(KnowledgeGapEngine engine,
                                KnowledgeGapFactory factory,
                                KnowledgeGapHistoryService historyService,
                                KnowledgeGapAuditService auditService,
                                KnowledgeGapMetrics metrics,
                                KnowledgeGapEventPublisher eventPublisher,
                                LearningAnalyticsService analyticsService,
                                PersonalizationService personalizationService,
                                RecommendationService recommendationService,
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
        this.profileRepository = profileRepository;
        this.tutorHistoryRepository = tutorHistoryRepository;
        this.interactionHistoryRepository = interactionHistoryRepository;
        this.feedbackHistoryRepository = feedbackHistoryRepository;
        this.adaptationHistoryRepository = adaptationHistoryRepository;
    }

    public KnowledgeGapReport detect(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        eventPublisher.publishStarted(new KnowledgeGapDetectionStartedEvent(studentId));

        KnowledgeGapContext context = buildContext(studentId);
        KnowledgeGapResult result = engine.detect(context);
        KnowledgeGapReport report = factory.build(studentId, context, result);

        int gapCount = report.missingConcepts().size() + report.weakConcepts().size()
                + report.prerequisiteGaps().size() + report.masteryGaps().size()
                + report.forgottenConcepts().size() + report.revisionNeeds().size();
        eventPublisher.publishDetected(new KnowledgeGapDetectedEvent(report.gapId(), studentId, gapCount));

        historyService.record(report);
        auditService.record(report.gapId(), context, result.profile());

        eventPublisher.publishStored(new KnowledgeGapStoredEvent(report.gapId(), studentId));

        metrics.recordReportGenerated(result.profile());

        eventPublisher.publishCompleted(new KnowledgeGapCompletedEvent(report.gapId(), studentId));

        return report;
    }

    public KnowledgeGapReport preview(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        KnowledgeGapContext context = buildContext(studentId);
        KnowledgeGapResult result = engine.detect(context);
        return factory.build(studentId, context, result);
    }

    public List<KnowledgeGapHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    private KnowledgeGapContext buildContext(Long studentId) {
        LearningAnalyticsReport analyticsReport = analyticsService.preview(studentId);
        PersonalizationProfile personalizationProfile = personalizationService.preview(studentId);
        RecommendationResult recommendationResult = recommendationService.preview(studentId);

        StudentLearningProfile profile = profileRepository.findByStudentId(studentId).orElse(null);
        List<TutorHistory> tutorHistory = tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<InteractionHistory> interactionHistory =
                interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<FeedbackHistory> feedbackHistory = feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<AdaptationHistory> adaptationHistory =
                adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        return KnowledgeGapContext.from(studentId, analyticsReport, personalizationProfile, recommendationResult,
                profile, tutorHistory, interactionHistory, feedbackHistory, adaptationHistory);
    }
}
