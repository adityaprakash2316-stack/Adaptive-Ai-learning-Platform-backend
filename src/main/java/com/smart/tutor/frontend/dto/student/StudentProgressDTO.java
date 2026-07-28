package com.smart.tutor.frontend.dto.student;

import java.util.List;

public record StudentProgressDTO(Double overallMasteryPercent, List<String> weakTopics, List<String> strongTopics,
                                  Integer totalHintUsage, Integer learningStreakDays,
                                  Integer totalTimeSpentMinutes) {

    public StudentProgressDTO {
        weakTopics = weakTopics == null ? List.of() : List.copyOf(weakTopics);
        strongTopics = strongTopics == null ? List.of() : List.copyOf(strongTopics);
    }
}
