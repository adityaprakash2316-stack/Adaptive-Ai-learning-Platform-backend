package com.smart.tutor.knowledgegap.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapCompletedEventTest {

    @Test
    void holdsGapIdAndStudentId() {
        KnowledgeGapCompletedEvent event = new KnowledgeGapCompletedEvent("gap-1", 7L);

        assertThat(event.gapId()).isEqualTo("gap-1");
        assertThat(event.studentId()).isEqualTo(7L);
    }
}
