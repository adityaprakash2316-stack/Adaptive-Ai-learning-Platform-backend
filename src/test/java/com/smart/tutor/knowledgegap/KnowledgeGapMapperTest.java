package com.smart.tutor.knowledgegap;

import com.smart.tutor.knowledgegap.dto.KnowledgeGapDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapMapperTest {

    private final KnowledgeGapMapper mapper = new KnowledgeGapMapper();

    @Test
    void toDtoCopiesAllReportFields() {
        KnowledgeGapScore severity = KnowledgeGapScore.of(0.8);
        KnowledgeGapConfidence confidence = KnowledgeGapConfidence.of(0.8);
        KnowledgeGapSummary summary = KnowledgeGapSummary.of("Headline", List.of("Highlight"));
        KnowledgeGapReport report = KnowledgeGapReport.of("gap-1-100", 1L, List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), severity, confidence, List.of("Recursion"), summary);

        KnowledgeGapDTO dto = mapper.toDto(report);

        assertThat(dto.gapId()).isEqualTo("gap-1-100");
        assertThat(dto.studentId()).isEqualTo(1L);
        assertThat(dto.severityValue()).isEqualTo(0.8);
        assertThat(dto.severityBand()).isEqualTo(KnowledgeGapScore.Band.HIGH);
        assertThat(dto.confidenceValue()).isEqualTo(0.8);
        assertThat(dto.confidenceBand()).isEqualTo(KnowledgeGapConfidence.Band.HIGH);
        assertThat(dto.recommendedRevisionAreas()).containsExactly("Recursion");
        assertThat(dto.headline()).isEqualTo("Headline");
        assertThat(dto.highlights()).containsExactly("Highlight");
    }
}
