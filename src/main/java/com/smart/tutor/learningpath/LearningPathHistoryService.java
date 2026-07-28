package com.smart.tutor.learningpath;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LearningPathHistoryService {

    private final LearningPathHistoryRepository repository;

    public LearningPathHistoryService(LearningPathHistoryRepository repository) {
        this.repository = repository;
    }

    public LearningPathHistory record(LearningPathResult result) {
        LearningPathHistory history = new LearningPathHistory();
        history.setLearningPathId(result.learningPathId());
        history.setStudentId(result.studentId());
        history.setPrimaryGoalType(result.learningGoals().isEmpty()
                ? "NONE" : result.learningGoals().get(0).type().name());
        history.setGoalCount(result.learningGoals().size());
        history.setMilestoneCount(result.milestones().size());
        history.setPriorityOrder(result.priorityOrder());
        history.setExpectedCompletionTimeline(result.expectedCompletionTimeline());
        history.setHeadline(result.learningSummary().headline());
        history.setHighlights(result.learningSummary().highlights());
        history.setGeneratedAt(result.timestamp());
        return repository.save(history);
    }

    public List<LearningPathHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<LearningPathHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
