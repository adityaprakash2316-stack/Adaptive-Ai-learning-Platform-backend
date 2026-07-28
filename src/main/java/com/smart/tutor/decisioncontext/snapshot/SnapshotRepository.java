package com.smart.tutor.decisioncontext.snapshot;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Snapshot Repository (Chapter 9A production hardening).
 *
 * Plain Spring Data JPA repository, same Repository Pattern every other
 * persistence-backed piece of this chapter (and codebase) already uses
 * -- see {@code DecisionContextAuditRepository} for the sibling this
 * mirrors.
 */
public interface SnapshotRepository extends JpaRepository<DecisionContextSnapshot, Long> {
    Optional<DecisionContextSnapshot> findBySnapshotId(String snapshotId);
    List<DecisionContextSnapshot> findByContextId(String contextId);
    List<DecisionContextSnapshot> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<DecisionContextSnapshot> findBySessionIdOrderByCreatedAtDesc(Long sessionId);
    List<DecisionContextSnapshot> findTop50ByOrderByCreatedAtDesc();
}
