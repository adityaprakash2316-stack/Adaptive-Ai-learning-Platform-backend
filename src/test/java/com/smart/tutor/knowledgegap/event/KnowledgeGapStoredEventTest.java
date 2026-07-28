package com.smart.tutor.knowledgegap.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapStoredEventTest {

    @Test
    void holdsGapIdAndStudentId() {
        KnowledgeGapStoredEvent event = new KnowledgeGapStoredEvent("gap-1", 7L);

        assertThat(event.gapId()).isEqualTo("gap-1");
        assertThat(event.studentId()).isEqualTo(7L);
    }
}
