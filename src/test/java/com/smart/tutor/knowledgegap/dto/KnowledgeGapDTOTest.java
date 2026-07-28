package com.smart.tutor.knowledgegap.dto;

import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGapDTOTest {

    private KnowledgeGapDTO build() {
        return new KnowledgeGapDTO("gap-1", 1L, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), 0.5, KnowledgeGapScore.Band.MEDIUM, 0.6, KnowledgeGapConfidence.Band.MEDIUM, List.of(),
                "headline", List.of(), LocalDateTime.now());
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        KnowledgeGapDTO dto = new KnowledgeGapDTO("gap-1", 1L, null, null, null, null, null, null, null, 0.5,
                KnowledgeGapScore.Band.MEDIUM, 0.6, KnowledgeGapConfidence.Band.MEDIUM, null, "headline", null,
                LocalDateTime.now());

        assertThat(dto.missingConcepts()).isEmpty();
        assertThat(dto.weakConcepts()).isEmpty();
        assertThat(dto.prerequisiteGaps()).isEmpty();
        assertThat(dto.masteryGaps()).isEmpty();
        assertThat(dto.forgottenConcepts()).isEmpty();
        assertThat(dto.revisionNeeds()).isEmpty();
        assertThat(dto.dependencyAnalysis()).isEmpty();
        assertThat(dto.recommendedRevisionAreas()).isEmpty();
        assertThat(dto.highlights()).isEmpty();
    }

    @Test
    void constructorRejectsNullGapId() {
        assertThatThrownBy(() -> new KnowledgeGapDTO(null, 1L, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), 0.5, KnowledgeGapScore.Band.MEDIUM, 0.6,
                KnowledgeGapConfidence.Band.MEDIUM, List.of(), "headline", List.of(), LocalDateTime.now()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullBands() {
        assertThatThrownBy(() -> new KnowledgeGapDTO("gap-1", 1L, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), 0.5, null, 0.6, KnowledgeGapConfidence.Band.MEDIUM, List.of(),
                "headline", List.of(), LocalDateTime.now())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void holdsProvidedScalarFields() {
        KnowledgeGapDTO dto = build();

        assertThat(dto.gapId()).isEqualTo("gap-1");
        assertThat(dto.studentId()).isEqualTo(1L);
        assertThat(dto.severityValue()).isEqualTo(0.5);
        assertThat(dto.confidenceValue()).isEqualTo(0.6);
        assertThat(dto.headline()).isEqualTo("headline");
    }
}
