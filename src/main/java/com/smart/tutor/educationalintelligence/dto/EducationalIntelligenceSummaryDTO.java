package com.smart.tutor.educationalintelligence.dto;

import java.util.List;
import java.util.Objects;

public record EducationalIntelligenceSummaryDTO(Long studentId, String headline, List<String> highlights) {

    public EducationalIntelligenceSummaryDTO {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(headline, "headline");
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
