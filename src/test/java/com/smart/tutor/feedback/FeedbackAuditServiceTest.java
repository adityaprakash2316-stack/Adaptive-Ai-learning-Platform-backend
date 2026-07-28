package com.smart.tutor.feedback;

import com.smart.tutor.model.FeedbackAudit;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.repository.FeedbackAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FeedbackAuditService} (Chapter 10E -- Feedback &amp; Reflection Engine,
 * "Audit Tests" category from the chapter brief's TESTING section).
 *
 * <p>Verifies {@link FeedbackAuditService#record} derives {@code feedbackCount}, {@code
 * averageFeedbackConfidence}, {@code achievementRecognitionCount}, {@code
 * improvementFlagCount}, and {@code finalReflectionState} from an already-built {@code
 * List<FeedbackHistory>} -- never querying the repository itself for that list -- and that the
 * three read methods delegate to the matching repository finder, mirroring {@code
 * ExecutionAuditServiceTest} in Chapter 9F.
 */
@ExtendWith(MockitoExtension.class)
class FeedbackAuditServiceTest {

    @Mock
    private FeedbackAuditRepository repository;

    private FeedbackAuditService service;

    @BeforeEach
    void setUp() {
        service = new FeedbackAuditService(repository);
    }

    private FeedbackHistory row(String feedbackType, double confidence, String reflectionState,
                                 List<String> improvementAreas) {
        FeedbackHistory history = new FeedbackHistory();
        history.setFeedbackType(feedbackType);
        history.setFeedbackConfidenceOverall(confidence);
        history.setReflectionState(reflectionState);
        history.setImprovementAreas(improvementAreas);
        return history;
    }

    @Test
    void recordDerivesAggregatesFromSessionHistory() {
        List<FeedbackHistory> sessionHistory = List.of(
                row("CORRECT_ANSWER_FEEDBACK", 0.6, "PROGRESSING", List.of("Explain more clearly")),
                row("ACHIEVEMENT_RECOGNITION", 0.8, "PROGRESSING", List.of()),
                row("SESSION_SUMMARY", 0.9, "EXCELLING", List.of("Review one example", "Slow down")));
        when(repository.save(any(FeedbackAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FeedbackAudit audit = service.record("tutor-1", 10L, 20L, sessionHistory);

        assertThat(audit.getTutorSessionId()).isEqualTo("tutor-1");
        assertThat(audit.getStudentId()).isEqualTo(10L);
        assertThat(audit.getSessionId()).isEqualTo(20L);
        assertThat(audit.getFeedbackCount()).isEqualTo(3);
        assertThat(audit.getAverageFeedbackConfidence()).isEqualTo((0.6 + 0.8 + 0.9) / 3.0);
        assertThat(audit.getAchievementRecognitionCount()).isEqualTo(1);
        assertThat(audit.getImprovementFlagCount()).isEqualTo(3);
        assertThat(audit.getFinalReflectionState()).isEqualTo("EXCELLING");

        ArgumentCaptor<FeedbackAudit> captor = ArgumentCaptor.forClass(FeedbackAudit.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(audit);
    }

    @Test
    void recordWithEmptySessionHistoryDefaultsToDeveloping() {
        when(repository.save(any(FeedbackAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FeedbackAudit audit = service.record("tutor-1", 10L, 20L, List.of());

        assertThat(audit.getFeedbackCount()).isZero();
        assertThat(audit.getAverageFeedbackConfidence()).isZero();
        assertThat(audit.getAchievementRecognitionCount()).isZero();
        assertThat(audit.getImprovementFlagCount()).isZero();
        assertThat(audit.getFinalReflectionState()).isEqualTo(ReflectionState.DEVELOPING.name());
    }

    @Test
    void recordRejectsNullTutorSessionId() {
        assertThatThrownBy(() -> service.record(null, 10L, 20L, List.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void recordRejectsNullStudentId() {
        assertThatThrownBy(() -> service.record("tutor-1", null, 20L, List.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void recordRejectsNullSessionHistory() {
        assertThatThrownBy(() -> service.record("tutor-1", 10L, 20L, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new FeedbackAudit()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forSessionDelegatesToRepository() {
        when(repository.findByTutorSessionIdOrderByCreatedAtDesc("tutor-1"))
                .thenReturn(List.of(new FeedbackAudit()));

        assertThat(service.forSession("tutor-1")).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new FeedbackAudit()));

        assertThat(service.recent()).hasSize(1);
    }
}
