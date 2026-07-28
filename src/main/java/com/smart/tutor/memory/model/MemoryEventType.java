package com.smart.tutor.memory.model;

/**
 * What kind of durable, cross-session learning fact a {@code
 * StudentMemoryEntry} records. Deliberately small and coarse -- this is a
 * resumption/summary signal, not a full event-sourcing log of everything
 * that happens in a session (that's what tutoring_sessions / conversation
 * history already are).
 */
public enum MemoryEventType {
    TOPIC_TAUGHT,
    WEAK_AREA_IDENTIFIED,
    STRONG_AREA_IDENTIFIED,
    MISTAKE_MADE,
    ACHIEVEMENT,
    PREFERENCE_OBSERVED,
    PLAN_GENERATED
}
