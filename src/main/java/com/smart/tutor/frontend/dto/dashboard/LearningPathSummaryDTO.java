package com.smart.tutor.frontend.dto.dashboard;

import java.time.LocalDate;
import java.util.List;

public record LearningPathSummaryDTO(String headline, List<String> highlights,
                                      LocalDate expectedCompletionTimeline) {

    public LearningPathSummaryDTO {
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
