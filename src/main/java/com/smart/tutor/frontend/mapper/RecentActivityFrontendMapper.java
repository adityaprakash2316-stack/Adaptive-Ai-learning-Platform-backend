package com.smart.tutor.frontend.mapper;

import com.smart.tutor.frontend.dto.workspace.RecentActivityItemDTO;
import com.smart.tutor.model.LessonHistory;
import com.smart.tutor.model.TutorHistory;
import org.springframework.stereotype.Component;

@Component
public class RecentActivityFrontendMapper {

    public RecentActivityItemDTO fromLessonHistory(LessonHistory history) {
        String description = "Lesson delivered: " + history.getObjective();
        return new RecentActivityItemDTO("LESSON", description, history.getCreatedAt());
    }

    public RecentActivityItemDTO fromTutorHistory(TutorHistory history) {
        String description = "Tutoring session " + history.getFinalStatus() + " ("
                + Math.round(history.getCompletionPercentage() * 100) + "% complete)";
        return new RecentActivityItemDTO("SESSION", description, history.getCreatedAt());
    }
}
