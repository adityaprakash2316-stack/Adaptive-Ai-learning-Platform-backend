package com.smart.tutor.frontend.dto.dashboard;

import java.util.List;

public record ReflectionSummaryDTO(String headline, List<String> highlights) {

    public ReflectionSummaryDTO {
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
