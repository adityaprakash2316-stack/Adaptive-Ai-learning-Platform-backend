package com.smart.tutor.frontend.dto.dashboard;

import java.util.List;

public record KnowledgeGapSummaryDTO(String headline, List<String> highlights, String severityBand) {

    public KnowledgeGapSummaryDTO {
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
