package com.smart.tutor.lesson;

import com.smart.tutor.model.LessonHistory;
import com.smart.tutor.repository.LessonHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lesson History Service (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>"Store Lesson History" (chapter brief's STORE section). Maps one {@link LessonContent} onto
 * a durable {@code LessonHistory} row and saves it, and turns raw {@code
 * LessonHistoryRepository} reads into a {@link LessonStatistics}. Mirrors {@code
 * ConversationHistoryService}'s shape from Chapter 10B: {@link #statistics()} first collapses
 * every lesson down to its single latest-delivery row via {@link
 * com.smart.tutor.repository.LessonHistoryRepository#findLatestDeliveryPerLesson()}, then
 * aggregates in Java -- an average and a group-by that would otherwise need a correlated
 * subquery nested inside a further aggregate, which plain JPQL does not express cleanly.
 *
 * <p>{@link #record(String, LessonContent, LessonState)} is expected to be called by {@link
 * LessonDeliveryService} after every {@code LessonDeliveryEngine#deliver} call, not only at
 * session end -- mirroring {@code ConversationHistoryService#record}'s own per-turn cadence in
 * Chapter 10B.
 */
@Service
public class LessonHistoryService {

    private final LessonHistoryRepository repository;

    public LessonHistoryService(LessonHistoryRepository repository) {
        this.repository = repository;
    }

    public LessonHistory record(String tutorSessionId, LessonContent content, LessonState state) {
        LessonHistory history = new LessonHistory();
        history.setLessonId(content.lessonId());
        history.setTutorSessionId(tutorSessionId);
        history.setStudentId(content.studentId());
        history.setSessionId(content.sessionId());
        history.setDeliveryNumber(state.deliveryCount());
        history.setLessonType(content.currentLesson().name());
        history.setCurrentExecutionStep(content.currentExecutionStep());
        history.setObjective(content.module().objective());
        history.setExpectedOutcome(content.module().expectedOutcome());
        return repository.save(history);
    }

    public List<LessonHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<LessonHistory> forLesson(String lessonId) {
        return repository.findByLessonIdOrderByDeliveryNumberAsc(lessonId);
    }

    public List<LessonHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }

    public LessonStatistics statistics() {
        List<LessonHistory> latestPerLesson = repository.findLatestDeliveryPerLesson();
        if (latestPerLesson.isEmpty()) {
            return LessonStatistics.empty();
        }

        long total = latestPerLesson.size();
        double averageDeliveryCount = latestPerLesson.stream()
                .mapToInt(LessonHistory::getDeliveryNumber)
                .average()
                .orElse(0.0);
        Map<String, Long> distribution = latestPerLesson.stream()
                .collect(Collectors.groupingBy(LessonHistory::getLessonType, Collectors.counting()));

        return new LessonStatistics(total, averageDeliveryCount, distribution);
    }
}
