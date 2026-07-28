package com.smart.tutor.learningpath;

import com.smart.tutor.learningpath.dto.LearningPathDTO;
import org.springframework.stereotype.Component;

@Component
public class LearningPathMapper {

    public LearningPathDTO toDto(LearningPathResult result) {
        return new LearningPathDTO(
                result.learningPathId(),
                result.studentId(),
                result.learningGoals(),
                result.learningRoadmap(),
                result.milestones(),
                result.progressTargets(),
                result.priorityOrder(),
                result.expectedCompletionTimeline(),
                result.learningSummary().headline(),
                result.learningSummary().highlights(),
                result.timestamp());
    }
}
