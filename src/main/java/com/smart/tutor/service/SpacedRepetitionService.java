package com.smart.tutor.service;

import com.smart.tutor.dto.ReviewDueDTO;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * StudentLearningProfile.forgettingRate and StudentConceptMastery.lastPracticed
 * were both already being computed and stored -- see
 * StudentLearningProfileService's own "heuristic v1" comment on
 * forgettingRate -- but nothing ever turned them into an actual schedule.
 * This is that: a real forgetting-curve estimate per concept, and a
 * "what's due for review right now" list.
 *
 * Retention model (deliberately simple, matching this codebase's existing
 * "heuristic v1" honesty about forgettingRate rather than pretending to
 * implement real spaced-repetition research like SM-2): standard
 * exponential decay, retention(t) = masteryScore * e^(-k * daysElapsed),
 * where k scales with the student's own forgettingRate (0.0-1.0) rather
 * than a fixed constant -- a student the system has observed forgets faster
 * decays faster. A concept is "due for review" once its estimated retention
 * drops below REVIEW_THRESHOLD, but only if the student had genuinely
 * learned it in the first place (MASTERY_FLOOR) -- a concept that was never
 * really mastered isn't "forgotten", it's just not learned yet, and belongs
 * in ordinary tutoring, not a review nudge.
 */
@Service
public class SpacedRepetitionService {

    private static final double REVIEW_THRESHOLD = 0.6;
    private static final double MASTERY_FLOOR = 0.5;
    private static final double DEFAULT_FORGETTING_RATE = 0.3; // used when the profile hasn't computed one yet

    private final StudentConceptMasteryRepository masteryRepository;
    private final StudentLearningProfileRepository profileRepository;
    private final ConceptRepository conceptRepository;

    public SpacedRepetitionService(StudentConceptMasteryRepository masteryRepository,
                                    StudentLearningProfileRepository profileRepository,
                                    ConceptRepository conceptRepository) {
        this.masteryRepository = masteryRepository;
        this.profileRepository = profileRepository;
        this.conceptRepository = conceptRepository;
    }

    public List<ReviewDueDTO> dueForReview(Long studentId) {
        double forgettingRate = profileRepository.findByStudentId(studentId)
                .map(StudentLearningProfile::getForgettingRate)
                .orElse(DEFAULT_FORGETTING_RATE);
        double k = Math.max(forgettingRate, 0.05) * 0.15; // see class javadoc for the model this scales

        return masteryRepository.findByStudentId(studentId).stream()
                .filter(m -> m.getMasteryScore() != null && m.getMasteryScore() >= MASTERY_FLOOR)
                .filter(m -> m.getLastPracticed() != null)
                .map(m -> toDueDto(m, k))
                .filter(dto -> dto.getEstimatedRetention() < REVIEW_THRESHOLD)
                .sorted(Comparator.comparingDouble(ReviewDueDTO::getEstimatedRetention)) // most urgently fading first
                .toList();
    }

    private ReviewDueDTO toDueDto(StudentConceptMastery mastery, double k) {
        long days = Duration.between(mastery.getLastPracticed(), LocalDateTime.now()).toDays();
        double retention = mastery.getMasteryScore() * Math.exp(-k * days);
        String name = conceptRepository.findById(mastery.getConceptId())
                .map(Concept::getName).orElse("concept #" + mastery.getConceptId());
        return new ReviewDueDTO(mastery.getConceptId(), name, mastery.getMasteryScore(), retention, days);
    }
}