package com.smart.tutor.frontend.dto.dashboard;

import java.util.List;

public record RecommendationSummaryDTO(String headline, List<String> highlights) {

    public RecommendationSummaryDTO {
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
