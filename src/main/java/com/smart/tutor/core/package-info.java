/**
 * Shared, chapter-agnostic building blocks introduced after Chapter 11G.
 *
 * <p>Every prior chapter (Personalization, Recommendation, Difficulty,
 * KnowledgeGap, Reflection, ...) independently defines its own
 * {@code XScore} / {@code XConfidence} record pair with an identical
 * 0.4 / 0.75 LOW-MEDIUM-HIGH banding rule, its own History/Audit entity
 * boilerplate ({@code id}, {@code createdAt}, {@code @PrePersist}), and its
 * own hand-rolled {@code LongAdder}/{@code DoubleAdder} metrics counters.
 * This package extracts that duplication into reusable types.
 *
 * <p><b>Existing chapters are intentionally left untouched.</b> Per the
 * project's own chapter-by-chapter build rules, prior chapters' APIs and
 * internals are not rewritten. This package exists so that Chapter 11H and
 * any chapter after it can depend on {@link com.smart.tutor.core.Score},
 * {@link com.smart.tutor.core.Confidence},
 * {@link com.smart.tutor.core.AuditableHistoryEntity}, and
 * {@link com.smart.tutor.core.MetricCounter} instead of re-declaring the
 * same value types and boilerplate again. Migrating an existing chapter
 * onto these types is a deliberate, separate decision -- not something this
 * package does implicitly.
 */
package com.smart.tutor.core;
