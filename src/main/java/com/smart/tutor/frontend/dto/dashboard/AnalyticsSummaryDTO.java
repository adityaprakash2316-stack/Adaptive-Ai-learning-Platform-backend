package com.smart.tutor.frontend.dto.dashboard;

import java.util.List;

public record AnalyticsSummaryDTO(String headline, List<String> highlights, double learningVelocity,
                                   String velocityBand) {

    public AnalyticsSummaryDTO {
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
