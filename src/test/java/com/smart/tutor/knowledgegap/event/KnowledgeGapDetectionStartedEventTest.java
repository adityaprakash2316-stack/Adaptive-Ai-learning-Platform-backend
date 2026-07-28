package com.smart.tutor.knowledgegap.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapDetectionStartedEventTest {

    @Test
    void holdsStudentId() {
        KnowledgeGapDetectionStartedEvent event = new KnowledgeGapDetectionStartedEvent(7L);

        assertThat(event.studentId()).isEqualTo(7L);
    }

    @Test
    void equalEventsAreEqualAndHaveSameHashCode() {
        KnowledgeGapDetectionStartedEvent a = new KnowledgeGapDetectionStartedEvent(7L);
        KnowledgeGapDetectionStartedEvent b = new KnowledgeGapDetectionStartedEvent(7L);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }
}
