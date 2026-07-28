package com.smart.tutor.conversation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ConversationMetrics}.
 *
 * <p>Verifies the live, in-process counters accumulate correctly across concurrent-shaped
 * sequences of calls and that {@link ConversationMetrics#snapshot()} computes {@code
 * averageTurnsPerCompletedConversation} as {@code 0.0} rather than dividing by zero when no
 * conversation has completed yet -- mirroring {@code TutorMetricsTest}'s coverage style from
 * Chapter 10A.
 */
class ConversationMetricsTest {

    @Test
    void snapshotStartsAtAllZeroes() {
        ConversationMetrics metrics = new ConversationMetrics();

        ConversationMetrics.ConversationMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalConversationsStarted()).isZero();
        assertThat(snapshot.totalMessagesGenerated()).isZero();
        assertThat(snapshot.totalConversationsCompleted()).isZero();
        assertThat(snapshot.averageTurnsPerCompletedConversation()).isEqualTo(0.0);
    }

    @Test
    void recordConversationStartedIncrementsCounter() {
        ConversationMetrics metrics = new ConversationMetrics();

        metrics.recordConversationStarted();
        metrics.recordConversationStarted();

        assertThat(metrics.snapshot().totalConversationsStarted()).isEqualTo(2);
    }

    @Test
    void recordMessageGeneratedIncrementsCounter() {
        ConversationMetrics metrics = new ConversationMetrics();

        metrics.recordMessageGenerated();
        metrics.recordMessageGenerated();
        metrics.recordMessageGenerated();

        assertThat(metrics.snapshot().totalMessagesGenerated()).isEqualTo(3);
    }

    @Test
    void recordConversationCompletedAccumulatesAverageTurnCount() {
        ConversationMetrics metrics = new ConversationMetrics();

        metrics.recordConversationCompleted(4);
        metrics.recordConversationCompleted(6);

        ConversationMetrics.ConversationMetricsSnapshot snapshot = metrics.snapshot();
        assertThat(snapshot.totalConversationsCompleted()).isEqualTo(2);
        assertThat(snapshot.averageTurnsPerCompletedConversation()).isEqualTo(5.0);
    }
}
