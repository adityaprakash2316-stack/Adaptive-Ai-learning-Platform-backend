package com.smart.tutor.success;

import com.smart.tutor.model.Intervention;
import com.smart.tutor.repository.InterventionRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Component
public class InterventionGenerator {

    private static final List<String> OPEN_STATUSES = List.of(
            InterventionStatus.PENDING.name(), InterventionStatus.SCHEDULED.name());

    private final InterventionRepository repository;

    public InterventionGenerator(InterventionRepository repository) {
        this.repository = repository;
    }

    public List<Intervention> generate(StudentRiskProfile riskProfile) {
        Objects.requireNonNull(riskProfile, "riskProfile");
        return riskProfile.indicators().stream()
                .filter(indicator -> !alreadyOpen(riskProfile.studentId(), indicator.category()))
                .map(indicator -> create(riskProfile.studentId(), indicator))
                .map(repository::save)
                .toList();
    }

    private boolean alreadyOpen(Long studentId, String category) {
        return !repository.findByStudentIdAndTriggerCategoryAndStatusIn(studentId, category, OPEN_STATUSES).isEmpty();
    }

    private static Intervention create(Long studentId, StudentRiskIndicator indicator) {
        Intervention intervention = new Intervention();
        intervention.setStudentId(studentId);
        intervention.setType(typeFor(indicator).name());
        intervention.setStatus(InterventionStatus.PENDING.name());
        intervention.setTriggerCategory(indicator.category());
        intervention.setDescription(indicator.description());
        intervention.setScheduledFor(LocalDateTime.now().plusDays(2));
        return intervention;
    }

    private static InterventionType typeFor(StudentRiskIndicator indicator) {
        return switch (indicator.category()) {
            case "ACADEMIC_PERFORMANCE" -> InterventionType.RECOVERY_PLAN;
            case "ENGAGEMENT" -> InterventionType.MOTIVATION_STRATEGY;
            case "GOAL_PROGRESS" -> InterventionType.FOLLOW_UP;
            case "KNOWLEDGE_GAPS" -> InterventionType.TUTOR_RECOMMENDATION;
            case "DECLINING_TREND" -> InterventionType.TEACHER_ALERT;
            default -> InterventionType.TUTOR_RECOMMENDATION;
        };
    }
}
