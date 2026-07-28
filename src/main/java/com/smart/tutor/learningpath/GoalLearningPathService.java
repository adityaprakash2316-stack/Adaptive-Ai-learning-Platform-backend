package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.event.LearningGoalCreatedEvent;
import com.smart.tutor.learningpath.event.LearningMilestoneCreatedEvent;
import com.smart.tutor.learningpath.event.LearningPathCompletedEvent;
import com.smart.tutor.learningpath.event.LearningPathEventPublisher;
import com.smart.tutor.learningpath.event.LearningPathGeneratedEvent;
import com.smart.tutor.learningpath.event.LearningPathStartedEvent;
import com.smart.tutor.learningpath.event.LearningPathStoredEvent;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class GoalLearningPathService {

    private final GoalLearningPathEngine engine;
    private final LearningPathFactory factory;
    private final LearningPathHistoryService historyService;
    private final LearningPathAuditService auditService;
    private final LearningPathMetrics metrics;
    private final LearningPathEventPublisher eventPublisher;
    private final LearningAnalyticsService analyticsService;
    private final PersonalizationService personalizationService;
    private final RecommendationService recommendationService;
    private final KnowledgeGapService knowledgeGapService;
    private final DifficultyAdaptationService difficultyAdaptationService;

    private final StudentLearningProfileRepository profileRepository;
    private final TutorHistoryRepository tutorHistoryRepository;
    private final AdaptationHistoryRepository adaptationHistoryRepository;

    public GoalLearningPathService(GoalLearningPathEngine engine,
                                    LearningPathFactory factory,
                                    LearningPathHistoryService historyService,
                                    LearningPathAuditService auditService,
                                    LearningPathMetrics metrics,
                                    LearningPathEventPublisher eventPublisher,
                                    LearningAnalyticsService analyticsService,
                                    PersonalizationService personalizationService,
                                    RecommendationService recommendationService,
                                    KnowledgeGapService knowledgeGapService,
                                    DifficultyAdaptationService difficultyAdaptationService,
                                    StudentLearningProfileRepository profileRepository,
                                    TutorHistoryRepository tutorHistoryRepository,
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
        this.difficultyAdaptationService = difficultyAdaptationService;
        this.profileRepository = profileRepository;
        this.tutorHistoryRepository = tutorHistoryRepository;
        this.adaptationHistoryRepository = adaptationHistoryRepository;
    }

    public LearningPathResult generate(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        eventPublisher.publishStarted(new LearningPathStartedEvent(studentId));

        LearningPathContext context = buildContext(studentId);
        GoalRecommendation recommendation = engine.plan(context);
        LearningPathResult result = factory.build(studentId, context, recommendation);

        recommendation.goals().forEach(goal -> eventPublisher.publishGoalCreated(
                new LearningGoalCreatedEvent(result.learningPathId(), studentId, goal.goalId(),
                        goal.type().name())));
        recommendation.milestones().forEach(milestone -> eventPublisher.publishMilestoneCreated(
                new LearningMilestoneCreatedEvent(result.learningPathId(), studentId, milestone.milestoneId(),
                        milestone.goalId())));

        eventPublisher.publishGenerated(new LearningPathGeneratedEvent(result.learningPathId(), studentId,
                recommendation.goals().size(), recommendation.milestones().size()));

        historyService.record(result);
        auditService.record(result.learningPathId(), context, recommendation);

        eventPublisher.publishStored(new LearningPathStoredEvent(result.learningPathId(), studentId));

        metrics.recordGenerated(recommendation);

        eventPublisher.publishCompleted(new LearningPathCompletedEvent(result.learningPathId(), studentId));

        return result;
    }

    public LearningPathResult preview(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        LearningPathContext context = buildContext(studentId);
        GoalRecommendation recommendation = engine.plan(context);
        return factory.build(studentId, context, recommendation);
    }

    public List<LearningPathHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    private LearningPathContext buildContext(Long studentId) {
        LearningAnalyticsReport analyticsReport = analyticsService.preview(studentId);
        PersonalizationProfile personalizationProfile = personalizationService.preview(studentId);
        RecommendationResult recommendationResult = recommendationService.preview(studentId);
        KnowledgeGapReport knowledgeGapReport = knowledgeGapService.preview(studentId);
        DifficultyProfile difficultyProfile = difficultyAdaptationService.preview(studentId);

        StudentLearningProfile profile = profileRepository.findByStudentId(studentId).orElse(null);
        List<TutorHistory> tutorHistory = tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<AdaptationHistory> adaptationHistory =
                adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        return LearningPathContext.from(studentId, analyticsReport, personalizationProfile, recommendationResult,
                knowledgeGapReport, difficultyProfile, profile, tutorHistory, adaptationHistory);
    }
}
