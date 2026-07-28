package com.smart.tutor.achievement;

import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalStatus;
import com.smart.tutor.model.Achievement;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.AchievementRepository;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class AchievementEngine {

    private static final double MASTERY_BADGE_THRESHOLD = 0.9;
    private static final int CERTIFICATE_GOAL_THRESHOLD = 5;

    private final StudentConceptMasteryRepository studentConceptMasteryRepository;
    private final ConceptRepository conceptRepository;
    private final GoalLearningPathService goalLearningPathService;
    private final AchievementRepository achievementRepository;

    public AchievementEngine(StudentConceptMasteryRepository studentConceptMasteryRepository,
                              ConceptRepository conceptRepository, GoalLearningPathService goalLearningPathService,
                              AchievementRepository achievementRepository) {
        this.studentConceptMasteryRepository = studentConceptMasteryRepository;
        this.conceptRepository = conceptRepository;
        this.goalLearningPathService = goalLearningPathService;
        this.achievementRepository = achievementRepository;
    }

    public List<Achievement> evaluateAndAward(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");
        List<Achievement> newlyAwarded = new ArrayList<>();

        List<StudentConceptMastery> mastered = studentConceptMasteryRepository.findByStudentId(studentId).stream()
                .filter(m -> m.getMasteryScore() != null && m.getMasteryScore() >= MASTERY_BADGE_THRESHOLD)
                .toList();
        for (StudentConceptMastery m : mastered) {
            String conceptName = conceptRepository.findById(m.getConceptId())
                    .map(Concept::getName).orElse("Concept #" + m.getConceptId());
            award(newlyAwarded, studentId, AchievementType.BADGE, "Mastered " + conceptName,
                    "Reached " + Math.round(m.getMasteryScore() * 100) + "% mastery in " + conceptName + ".");
        }

        List<LearningGoal> goals = goalLearningPathService.preview(studentId).learningGoals();
        List<LearningGoal> completed = goals.stream().filter(g -> g.status() == LearningGoalStatus.COMPLETED).toList();
        for (LearningGoal goal : completed) {
            award(newlyAwarded, studentId, AchievementType.MILESTONE, "Completed goal: " + goal.title(),
                    "Achieved the learning goal \"" + goal.title() + "\".");
        }

        if (completed.size() >= CERTIFICATE_GOAL_THRESHOLD) {
            award(newlyAwarded, studentId, AchievementType.CERTIFICATE, "Learning Path Certificate",
                    "Completed " + completed.size() + " learning goals.");
        }

        return newlyAwarded;
    }

    public List<Achievement> forStudent(Long studentId) {
        return achievementRepository.findByStudentIdOrderByAwardedAtDesc(studentId);
    }

    private void award(List<Achievement> newlyAwarded, Long studentId, AchievementType type, String title,
                        String description) {
        if (achievementRepository.findByStudentIdAndTitle(studentId, title).isPresent()) {
            return;
        }
        Achievement achievement = new Achievement();
        achievement.setStudentId(studentId);
        achievement.setType(type.name());
        achievement.setTitle(title);
        achievement.setDescription(description);
        newlyAwarded.add(achievementRepository.save(achievement));
    }
}
