package com.smart.tutor.adaptation;

import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

@Component
public class LearningProfileUpdater {

    private static final double NUDGE_WEIGHT = 0.2;

    private final StudentLearningProfileRepository repository;

    public LearningProfileUpdater(StudentLearningProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProfileChanges update(AdaptationContext context, AdaptationProfile profile) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(profile, "profile");

        StudentLearningProfile entity = repository.findByStudentId(context.studentId())
                .orElseGet(() -> {
                    StudentLearningProfile p = new StudentLearningProfile();
                    p.setStudentId(context.studentId());
                    return p;
                });

        double motivationBefore = entity.getMotivationScore() == null ? profile.engagementValue() : entity.getMotivationScore();
        double persistenceBefore = entity.getPersistenceScore() == null ? profile.completionFraction() : entity.getPersistenceScore();

        double motivationAfter = nudge(motivationBefore, profile.engagementValue());
        double persistenceAfter = nudge(persistenceBefore, profile.completionFraction());

        entity.setMotivationScore(motivationAfter);
        entity.setPersistenceScore(persistenceAfter);

        List<String> strongConcepts = mergeUnique(entity.getStrongConcepts(), profile.strengths());
        List<String> weakConcepts = mergeUnique(entity.getWeakConcepts(), profile.improvementAreas());
        entity.setStrongConcepts(strongConcepts);
        entity.setWeakConcepts(weakConcepts);

        entity.setLastUpdated(java.time.LocalDateTime.now());
        StudentLearningProfile saved = repository.save(entity);

        return new ProfileChanges(
                context.studentId(),
                saved.getLearningStyle(),
                motivationBefore,
                motivationAfter,
                persistenceBefore,
                persistenceAfter,
                strongConcepts,
                weakConcepts);
    }

    private double nudge(double current, double signal) {
        double nudged = current + ((signal - current) * NUDGE_WEIGHT);
        return Math.max(0.0, Math.min(1.0, nudged));
    }

    private List<String> mergeUnique(List<String> existing, List<String> additions) {
        LinkedHashSet<String> merged = new LinkedHashSet<>(existing == null ? List.of() : existing);
        if (additions != null) {
            merged.addAll(additions);
        }
        return new ArrayList<>(merged);
    }

    public record ProfileChanges(
            Long studentId,
            String learningStyle,
            double motivationScoreBefore,
            double motivationScoreAfter,
            double persistenceScoreBefore,
            double persistenceScoreAfter,
            List<String> strongConcepts,
            List<String> weakConcepts) {
    }
}
