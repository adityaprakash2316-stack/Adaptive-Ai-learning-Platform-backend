package com.smart.tutor.adaptive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link TutorSessionManager}.
 *
 * <p>Verifies {@link TutorSessionManager#create(TutorContext)} allocates and stores a new {@link
 * TutorSession}, {@link TutorSessionManager#save(TutorSession)} replaces the stored copy, {@link
 * TutorSessionManager#find(String)} and {@link TutorSessionManager#require(String)} differ only
 * in how a missing session is reported, and that a session is never evicted on its own after a
 * terminal status is reached -- mirroring the live-registry role {@code ExecutionMetrics} plays
 * for in-process counters in Chapter 9F, applied here to session storage instead.
 */
class TutorSessionManagerTest {

    private TutorSessionManager manager;

    @BeforeEach
    void setUp() {
        manager = new TutorSessionManager();
    }

    private TutorContext context() {
        return new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(), Set.of(), Set.of(), 10, LocalDateTime.now());
    }

    @Test
    void createAllocatesAndStoresNewSession() {
        TutorSession session = manager.create(context());

        assertThat(session.tutorSessionId()).startsWith("tutor-");
        assertThat(session.state().status()).isEqualTo(TutorStatus.CREATED);
        assertThat(manager.find(session.tutorSessionId())).contains(session);
        assertThat(manager.activeCount()).isEqualTo(1);
    }

    @Test
    void saveReplacesStoredCopyWithNewerOne() {
        TutorSession created = manager.create(context());
        TutorState newState = new TutorState(TutorStatus.RUNNING, 0, 0, 0.0, null, LocalDateTime.now());
        TutorResponse response = TutorResponse.forStep(created.tutorSessionId(), null, false, false, TutorStatus.RUNNING);
        TutorSession updated = created.withState(newState, response);

        manager.save(updated);

        assertThat(manager.find(created.tutorSessionId())).contains(updated);
        assertThat(manager.activeCount()).isEqualTo(1);
    }

    @Test
    void findReturnsEmptyForUnknownSession() {
        assertThat(manager.find("does-not-exist")).isEmpty();
    }

    @Test
    void requireThrowsForUnknownSession() {
        assertThatThrownBy(() -> manager.require("does-not-exist"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("does-not-exist");
    }

    @Test
    void requireReturnsStoredSessionForKnownId() {
        TutorSession session = manager.create(context());

        assertThat(manager.require(session.tutorSessionId())).isEqualTo(session);
    }

    @Test
    void sessionRemainsFindableAfterTerminalStatus() {
        TutorSession created = manager.create(context());
        TutorState completedState = new TutorState(TutorStatus.COMPLETED, 0, 0, 100.0, null, LocalDateTime.now());
        TutorResponse response = TutorResponse.forStep(created.tutorSessionId(), null, false, false, TutorStatus.COMPLETED);
        manager.save(created.withState(completedState, response));

        assertThat(manager.find(created.tutorSessionId())).isPresent();
        assertThat(manager.activeCount()).isEqualTo(1);
    }
}
