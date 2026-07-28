package com.smart.tutor.reflection;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.ReflectionHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.reflection.event.ReflectionCompletedEvent;
import com.smart.tutor.reflection.event.ReflectionEventPublisher;
import com.smart.tutor.reflection.event.ReflectionGeneratedEvent;
import com.smart.tutor.reflection.event.ReflectionStartedEvent;
import com.smart.tutor.reflection.event.ReflectionStoredEvent;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Service
public class SelfReflectionService {

    private final SelfReflectionEngine engine;
    private final ReflectionFactory factory;
    private final ReflectionHistoryService historyService;
    private final ReflectionAuditService auditService;
    private final ReflectionMetrics metrics;
    private final ReflectionEventPublisher eventPublisher;
    private final ReflectionUpstreamGateway upstreamGateway;

    private final StudentLearningProfileRepository profileRepository;
    private final TutorHistoryRepository tutorHistoryRepository;
    private final InteractionHistoryRepository interactionHistoryRepository;
    private final FeedbackHistoryRepository feedbackHistoryRepository;
    private final AdaptationHistoryRepository adaptationHistoryRepository;

    public SelfReflectionService(SelfReflectionEngine engine,
                                  ReflectionFactory factory,
                                  ReflectionHistoryService historyService,
                                  ReflectionAuditService auditService,
                                  ReflectionMetrics metrics,
                                  ReflectionEventPublisher eventPublisher,
                                  ReflectionUpstreamGateway upstreamGateway,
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
        this.upstreamGateway = upstreamGateway;
        this.profileRepository = profileRepository;
        this.tutorHistoryRepository = tutorHistoryRepository;
        this.interactionHistoryRepository = interactionHistoryRepository;
        this.feedbackHistoryRepository = feedbackHistoryRepository;
        this.adaptationHistoryRepository = adaptationHistoryRepository;
    }

    @Transactional
    public ReflectionReport evaluate(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        eventPublisher.publishStarted(new ReflectionStartedEvent(studentId));

        ReflectionContext context = buildContext(studentId);
        SelfReflectionEngine.Outcome outcome = engine.generate(context);
        ReflectionReport report = factory.build(studentId, context, outcome);

        eventPublisher.publishGenerated(new ReflectionGeneratedEvent(report.reflectionId(), studentId,
                report.reflectionScore().value()));

        historyService.record(report);
        auditService.record(report.reflectionId(), context, outcome.result());

        eventPublisher.publishStored(new ReflectionStoredEvent(report.reflectionId(), studentId));

        metrics.recordReflectionGenerated(report);

        eventPublisher.publishCompleted(new ReflectionCompletedEvent(report.reflectionId(), studentId));

        return report;
    }

    @Transactional(readOnly = true)
    public ReflectionReport preview(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        ReflectionContext context = buildContext(studentId);
        SelfReflectionEngine.Outcome outcome = engine.generate(context);
        return factory.build(studentId, context, outcome);
    }

    @Transactional(readOnly = true)
    public List<ReflectionHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    private ReflectionContext buildContext(Long studentId) {
        CompletableFuture<LearningAnalyticsReport> analyticsFuture = upstreamGateway.analyticsPreview(studentId);
        CompletableFuture<PersonalizationProfile> personalizationFuture =
                upstreamGateway.personalizationPreview(studentId);
        CompletableFuture<RecommendationResult> recommendationFuture =
                upstreamGateway.recommendationPreview(studentId);
        CompletableFuture<KnowledgeGapReport> knowledgeGapFuture = upstreamGateway.knowledgeGapPreview(studentId);
        CompletableFuture<DifficultyProfile> difficultyFuture = upstreamGateway.difficultyPreview(studentId);
        CompletableFuture<LearningPathResult> learningPathFuture = upstreamGateway.learningPathPreview(studentId);

        CompletableFuture<Void> allUpstreamCalls = CompletableFuture.allOf(analyticsFuture, personalizationFuture,
                recommendationFuture, knowledgeGapFuture, difficultyFuture, learningPathFuture);

        LearningAnalyticsReport analyticsReport;
        PersonalizationProfile personalizationProfile;
        RecommendationResult recommendationResult;
        KnowledgeGapReport knowledgeGapReport;
        DifficultyProfile difficultyProfile;
        LearningPathResult learningPathResult;
        try {
            allUpstreamCalls.join();
            analyticsReport = analyticsFuture.join();
            personalizationProfile = personalizationFuture.join();
            recommendationResult = recommendationFuture.join();
            knowledgeGapReport = knowledgeGapFuture.join();
            difficultyProfile = difficultyFuture.join();
            learningPathResult = learningPathFuture.join();
        } catch (CompletionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new ReflectionUpstreamUnavailableException("unknown", studentId, cause == null ? e : cause);
        }

        StudentLearningProfile studentLearningProfile = profileRepository.findByStudentId(studentId).orElse(null);
        List<TutorHistory> tutorHistory = tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<InteractionHistory> interactionHistory =
                interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<FeedbackHistory> feedbackHistory = feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<AdaptationHistory> adaptationHistory =
                adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        return ReflectionContext.from(studentId, analyticsReport, personalizationProfile, recommendationResult,
                knowledgeGapReport, difficultyProfile, learningPathResult, studentLearningProfile, tutorHistory,
                interactionHistory, feedbackHistory, adaptationHistory);
    }
}
