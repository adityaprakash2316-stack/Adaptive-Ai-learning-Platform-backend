package com.smart.tutor.service.timeline;

import com.smart.tutor.dto.TimelineDTO;
import com.smart.tutor.event.LearningPathChangedEvent;
import com.smart.tutor.event.MasteryAchievedEvent;
import com.smart.tutor.event.QuizCompletedEvent;
import com.smart.tutor.event.ReportGeneratedEvent;
import com.smart.tutor.event.BehaviorPredictedEvent;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.TimelineEvent;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.TimelineRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Timeline Engine (Phase 2, Priority 3).
 *
 * Listens to the events Phase 2 already fires and turns the ones a
 * student or teacher would actually want to see into a TimelineEvent
 * row -- "Mastered Graphs", "Learning path changed", "Quiz generated",
 * "Weekly report ready", "Flagged as frustrated". Deliberately NOT a
 * listener on every StudentBehavior row / TurnCompletedEvent: that would
 * make the timeline as noisy as the raw behavior log it's meant to be a
 * readable summary of. Only BehaviorPredictedEvent labels in
 * {@link #NOTABLE_LABELS} become timeline entries, for the same reason.
 */
@Service
public class TimelineService {

    // Behavior-analyzer labels worth surfacing to a student/teacher directly.
    // CONFUSED/FRUSTRATED/STUCK are the ones a teacher would want an alert
    // for; steady-state labels (e.g. ENGAGED) would just be noise here.
    private static final Set<String> NOTABLE_LABELS = Set.of("CONFUSED", "FRUSTRATED", "STUCK", "DISENGAGED");

    private final TimelineRepository repository;
    private final ConceptRepository conceptRepository;

    public TimelineService(TimelineRepository repository, ConceptRepository conceptRepository) {
        this.repository = repository;
        this.conceptRepository = conceptRepository;
    }

    @EventListener
    @Transactional
    public void onMasteryAchieved(MasteryAchievedEvent event) {
        String conceptName = conceptName(event.conceptId());
        TimelineEvent entry = base(event.studentId(), event.sessionId(), event.occurredAt(), "MASTERY_ACHIEVED");
        entry.setTitle(conceptName != null ? "Mastered " + conceptName : "Mastery achieved");
        entry.setDescription("Reached mastery with a score of " + Math.round(event.masteryScore() * 100) + "%.");
        entry.setConcept(conceptName);
        entry.setConfidence(event.masteryScore());
        entry.setIcon("trophy");
        entry.setColor("green");
        repository.save(entry);
    }

    @EventListener
    @Transactional
    public void onLearningPathChanged(LearningPathChangedEvent event) {
        String fromName = conceptName(event.previousConceptId());
        String toName = conceptName(event.recommendedConceptId());
        TimelineEvent entry = base(event.studentId(), null, event.occurredAt(), "LEARNING_PATH_CHANGED");
        entry.setTitle("Learning path changed");
        entry.setDescription((fromName != null ? "Moved on from " + fromName : "Path updated")
                + (toName != null ? " to " + toName + "." : "."));
        entry.setConcept(toName);
        entry.setIcon("path");
        entry.setColor("blue");
        repository.save(entry);
    }

    @EventListener
    @Transactional
    public void onQuizCompleted(QuizCompletedEvent event) {
        String conceptName = conceptName(event.conceptId());
        TimelineEvent entry = base(event.studentId(), null, event.occurredAt(), "QUIZ_COMPLETED");
        entry.setTitle((conceptName != null ? conceptName + " quiz" : "Quiz") + " generated");
        entry.setDescription(event.questionCount() + " " + event.quizType().toLowerCase() + " question(s) generated.");
        entry.setConcept(conceptName);
        entry.setIcon("quiz");
        entry.setColor("amber");
        repository.save(entry);
    }

    @EventListener
    @Transactional
    public void onReportGenerated(ReportGeneratedEvent event) {
        TimelineEvent entry = base(event.studentId(), null, event.occurredAt(), "REPORT_GENERATED");
        entry.setTitle(capitalize(event.periodType()) + " report ready");
        entry.setDescription("Overall mastery at " + Math.round(event.overallMasteryPercent()) + "%.");
        entry.setConfidence(event.overallMasteryPercent() / 100.0);
        entry.setIcon("report");
        entry.setColor("blue");
        repository.save(entry);
    }

    @EventListener
    @Transactional
    public void onBehaviorPredicted(BehaviorPredictedEvent event) {
        if (!NOTABLE_LABELS.contains(event.label())) return;
        TimelineEvent entry = base(event.studentId(), event.sessionId(), event.occurredAt(), "BEHAVIOR_FLAGGED");
        entry.setTitle("Flagged as " + event.label().toLowerCase());
        entry.setDescription(event.recommendedAction());
        entry.setConfidence(event.confidence());
        entry.setIcon("alert");
        entry.setColor("red");
        repository.save(entry);
    }

    public List<TimelineDTO> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByTimestampDesc(studentId).stream().map(this::toDto).toList();
    }

    public List<TimelineDTO> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByTimestampAsc(sessionId).stream().map(this::toDto).toList();
    }

    private TimelineEvent base(Long studentId, Long sessionId, java.time.LocalDateTime timestamp, String eventType) {
        TimelineEvent entry = new TimelineEvent();
        entry.setStudentId(studentId);
        entry.setSessionId(sessionId);
        entry.setTimestamp(timestamp != null ? timestamp : java.time.LocalDateTime.now());
        entry.setEventType(eventType);
        return entry;
    }

    private String conceptName(Long conceptId) {
        if (conceptId == null) return null;
        return conceptRepository.findById(conceptId).map(Concept::getName).orElse(null);
    }

    private String capitalize(String s) {
        if (s == null || s.isBlank()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private TimelineDTO toDto(TimelineEvent entity) {
        TimelineDTO dto = new TimelineDTO();
        dto.setId(entity.getId());
        dto.setStudentId(entity.getStudentId());
        dto.setSessionId(entity.getSessionId());
        dto.setTimestamp(entity.getTimestamp());
        dto.setEventType(entity.getEventType());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setConcept(entity.getConcept());
        dto.setDifficulty(entity.getDifficulty());
        dto.setConfidence(entity.getConfidence());
        dto.setIcon(entity.getIcon());
        dto.setColor(entity.getColor());
        return dto;
    }
}
