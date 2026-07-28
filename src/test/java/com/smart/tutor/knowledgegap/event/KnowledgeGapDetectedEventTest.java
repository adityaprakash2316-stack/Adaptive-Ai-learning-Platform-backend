package com.smart.tutor.knowledgegap.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapDetectedEventTest {

    @Test
    void holdsGapIdStudentIdAndGapCount() {
        KnowledgeGapDetectedEvent event = new KnowledgeGapDetectedEvent("gap-1", 7L, 4);

        assertThat(event.gapId()).isEqualTo("gap-1");
        assertThat(event.studentId()).isEqualTo(7L);
        assertThat(event.gapCount()).isEqualTo(4);
    }
}
