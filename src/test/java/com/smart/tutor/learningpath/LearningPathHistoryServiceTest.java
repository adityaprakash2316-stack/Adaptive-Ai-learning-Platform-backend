package com.smart.tutor.learningpath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LearningPathHistoryServiceTest {

    @Mock
    private LearningPathHistoryRepository repository;

    private LearningPathHistoryService service;

    @BeforeEach
    void setUp() {
        service = new LearningPathHistoryService(repository);
    }

    private LearningPathResult result() {
        LearningGoal goal = LearningGoal.of("goal-1", 1L, LearningGoalType.SHORT_TERM, "Goal", "description",
                List.of("Loops"), LearningGoalPriority.HIGH, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));
        RoadmapSummary roadmapSummary = RoadmapSummary.of("Roadmap headline", List.of("Stage 1"));
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-1", 1L, List.of(), roadmapSummary);
        LearningPathSummary summary = LearningPathSummary.of("Learning path headline", List.of("Highlight"));
        return LearningPathResult.of("learning-path-1", 1L, List.of(goal), roadmap, List.of(), List.of(),
                List.of("goal-1"), LocalDate.now().plusDays(7), summary);
    }

    @Test
    void recordMapsResultFieldsOntoLearningPathHistoryAndSaves() {
        when(repository.save(any(LearningPathHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LearningPathHistory saved = service.record(result());

        ArgumentCaptor<LearningPathHistory> captor = ArgumentCaptor.forClass(LearningPathHistory.class);
        verify(repository).save(captor.capture());
        LearningPathHistory history = captor.getValue();

        assertThat(history.getLearningPathId()).isEqualTo("learning-path-1");
        assertThat(history.getStudentId()).isEqualTo(1L);
        assertThat(history.getPrimaryGoalType()).isEqualTo("SHORT_TERM");
        assertThat(history.getGoalCount()).isEqualTo(1);
        assertThat(history.getMilestoneCount()).isEqualTo(0);
        assertThat(history.getPriorityOrder()).containsExactly("goal-1");
        assertThat(history.getHeadline()).isEqualTo("Learning path headline");
        assertThat(history.getHighlights()).containsExactly("Highlight");
        assertThat(saved).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new LearningPathHistory()));

        List<LearningPathHistory> historyList = service.forStudent(1L);

        assertThat(historyList).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new LearningPathHistory()));

        List<LearningPathHistory> historyList = service.recent();

        assertThat(historyList).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
