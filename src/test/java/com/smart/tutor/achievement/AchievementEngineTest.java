package com.smart.tutor.achievement;

import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.model.Achievement;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.AchievementRepository;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AchievementEngineTest {

    @Mock private StudentConceptMasteryRepository studentConceptMasteryRepository;
    @Mock private ConceptRepository conceptRepository;
    @Mock private GoalLearningPathService goalLearningPathService;
    @Mock private AchievementRepository achievementRepository;

    @Test
    void awardsBadgeForMasteredConceptOnce() {
        StudentConceptMastery mastered = new StudentConceptMastery();
        mastered.setConceptId(5L);
        mastered.setMasteryScore(0.95);
        when(studentConceptMasteryRepository.findByStudentId(1L)).thenReturn(List.of(mastered));
        when(conceptRepository.findById(5L)).thenReturn(Optional.of(concept("Fractions")));
        when(goalLearningPathService.preview(1L)).thenReturn(InsightsTestFixtures.learningPathResult());
        when(achievementRepository.findByStudentIdAndTitle(1L, "Mastered Fractions")).thenReturn(Optional.empty());
        when(achievementRepository.save(any(Achievement.class))).thenAnswer(inv -> inv.getArgument(0));

        AchievementEngine engine = new AchievementEngine(studentConceptMasteryRepository, conceptRepository,
                goalLearningPathService, achievementRepository);

        List<Achievement> awarded = engine.evaluateAndAward(1L);

        assertThat(awarded).extracting(Achievement::getTitle).contains("Mastered Fractions");
    }

    @Test
    void doesNotDuplicateAlreadyAwardedAchievement() {
        StudentConceptMastery mastered = new StudentConceptMastery();
        mastered.setConceptId(5L);
        mastered.setMasteryScore(0.95);
        when(studentConceptMasteryRepository.findByStudentId(1L)).thenReturn(List.of(mastered));
        when(conceptRepository.findById(5L)).thenReturn(Optional.of(concept("Fractions")));
        when(goalLearningPathService.preview(1L)).thenReturn(InsightsTestFixtures.learningPathResult());
        when(achievementRepository.findByStudentIdAndTitle(1L, "Mastered Fractions"))
                .thenReturn(Optional.of(new Achievement()));

        AchievementEngine engine = new AchievementEngine(studentConceptMasteryRepository, conceptRepository,
                goalLearningPathService, achievementRepository);

        List<Achievement> awarded = engine.evaluateAndAward(1L);

        assertThat(awarded).isEmpty();
    }

    private static Concept concept(String name) {
        Concept c = new Concept();
        c.setName(name);
        return c;
    }
}
