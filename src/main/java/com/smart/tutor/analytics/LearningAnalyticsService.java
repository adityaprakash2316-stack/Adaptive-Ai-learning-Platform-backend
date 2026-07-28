package com.smart.tutor.analytics;

import com.smart.tutor.analytics.event.AnalyticsCompletedEvent;
import com.smart.tutor.analytics.event.AnalyticsEventPublisher;
import com.smart.tutor.analytics.event.AnalyticsGeneratedEvent;
import com.smart.tutor.analytics.event.AnalyticsStartedEvent;
import com.smart.tutor.analytics.event.AnalyticsStoredEvent;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.AnalyticsHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.LearningDiagnosisHistory;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
import com.smart.tutor.repository.LearningDiagnosisHistoryRepository;
import com.smart.tutor.repository.StudentBehaviorRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Learning Analytics Service (Chapter 11A -- Learning Analytics Engine).
 *
 * <p>The only class in this package that touches persistence repositories directly -- it pulls
 * the six allowed history types plus {@code StudentLearningProfile} for a student, builds a
 * {@link LearningAnalyticsContext}, drives the {@link LearningAnalyticsEngine}, and (for {@link
 * #generate}) persists a history + audit row, records metrics, and publishes the four lifecycle
 * events. This is a strictly read-then-write-analytics-only-tables service: nothing here ever
 * calls a setter on {@code StudentLearningProfile}, {@code Memory}, or the Knowledge Graph.
 *
 * <p>Exposes two entry points because the API surface needs both a persisting action (POST
 * /generate) and read-only report views (GET /report, GET /trends) that don't create a new
 * history row every time someone looks at a dashboard:
 * <ul>
 *   <li>{@link #generate} -- builds a report, persists history + audit, records metrics,
 *       publishes events. Backs {@code POST /api/v1/analytics/generate}.</li>
 *   <li>{@link #preview} -- builds the same report fresh from current history, but persists
 *       nothing and publishes nothing. Backs {@code GET /api/v1/analytics/report/{studentId}}
 *       and {@code GET /api/v1/analytics/trends/{studentId}}.</li>
 * </ul>
 */
@Service
public class LearningAnalyticsService {

    private final LearningAnalyticsEngine engine;
    private final AnalyticsFactory factory;
    private final AnalyticsHistoryService historyService;
    private final AnalyticsAuditService auditService;
    private final LearningMetrics metrics;
    private final AnalyticsEventPublisher eventPublisher;

    private final StudentLearningProfileRepository profileRepository;
    private final TutorHistoryRepository tutorHistoryRepository;
    private final InteractionHistoryRepository interactionHistoryRepository;
    private final FeedbackHistoryRepository feedbackHistoryRepository;
    private final AdaptationHistoryRepository adaptationHistoryRepository;
    private final LearningDiagnosisHistoryRepository diagnosisHistoryRepository;
    private final StudentBehaviorRepository behaviorRepository;

    public LearningAnalyticsService(LearningAnalyticsEngine engine,
                                     AnalyticsFactory factory,
                                     AnalyticsHistoryService historyService,
                                     AnalyticsAuditService auditService,
                                     LearningMetrics metrics,
                                     AnalyticsEventPublisher eventPublisher,
                                     StudentLearningProfileRepository profileRepository,
                                     TutorHistoryRepository tutorHistoryRepository,
                                     InteractionHistoryRepository interactionHistoryRepository,
                                     FeedbackHistoryRepository feedbackHistoryRepository,
                                     AdaptationHistoryRepository adaptationHistoryRepository,
                                     LearningDiagnosisHistoryRepository diagnosisHistoryRepository,
                                     StudentBehaviorRepository behaviorRepository) {
        this.engine = engine;
        this.factory = factory;
        this.historyService = historyService;
        this.auditService = auditService;
        this.metrics = metrics;
        this.eventPublisher = eventPublisher;
        this.profileRepository = profileRepository;
        this.tutorHistoryRepository = tutorHistoryRepository;
        this.interactionHistoryRepository = interactionHistoryRepository;
        this.feedbackHistoryRepository = feedbackHistoryRepository;
        this.adaptationHistoryRepository = adaptationHistoryRepository;
        this.diagnosisHistoryRepository = diagnosisHistoryRepository;
        this.behaviorRepository = behaviorRepository;
    }

    public LearningAnalyticsReport generate(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        eventPublisher.publishStarted(new AnalyticsStartedEvent(studentId));

        LearningAnalyticsContext context = buildContext(studentId);
        LearningAnalyticsEngine.Outcome outcome = engine.generate(context);
        LearningAnalyticsReport report = factory.build(studentId, context, outcome);

        eventPublisher.publishGenerated(new AnalyticsGeneratedEvent(report.analyticsId(), studentId,
                report.insights().size()));

        historyService.record(report);
        auditService.record(report.analyticsId(), context, outcome.result());

        eventPublisher.publishStored(new AnalyticsStoredEvent(report.analyticsId(), studentId));

        metrics.recordReportGenerated(outcome.result());

        eventPublisher.publishCompleted(new AnalyticsCompletedEvent(report.analyticsId(), studentId));

        return report;
    }

    public LearningAnalyticsReport preview(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        LearningAnalyticsContext context = buildContext(studentId);
        LearningAnalyticsEngine.Outcome outcome = engine.generate(context);
        return factory.build(studentId, context, outcome);
    }

    public List<AnalyticsHistory> historyForStudent(Long studentId) {
        return historyService.forStudent(studentId);
    }

    private LearningAnalyticsContext buildContext(Long studentId) {
        StudentLearningProfile profile = profileRepository.findByStudentId(studentId).orElse(null);
        List<TutorHistory> tutorHistory = tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<InteractionHistory> interactionHistory =
                interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<FeedbackHistory> feedbackHistory = feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<AdaptationHistory> adaptationHistory =
                adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<LearningDiagnosisHistory> diagnosisHistory =
                diagnosisHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<StudentBehavior> behaviorHistory = behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId);

        return LearningAnalyticsContext.from(studentId, profile, tutorHistory, interactionHistory, feedbackHistory,
                adaptationHistory, diagnosisHistory, behaviorHistory);
    }
}
