package com.smart.tutor.repository;
import com.smart.tutor.model.StrategyAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
/**
 * Strategy Audit Repository (Chapter 9D -- Strategy Selection Engine).
 *
 * Mirrors {@code LearningDiagnosisAuditRepository}'s shape exactly:
 * per-student/session lookups plus a recent-rows window. No aggregate
 * queries here -- {@code StrategyStatistics} is computed from {@link
 * com.smart.tutor.model.StrategyHistory} only, the same split Chapter
 * 9C follows.
 */
public interface StrategyAuditRepository extends JpaRepository<StrategyAudit, Long> {
    List<StrategyAudit> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<StrategyAudit> findBySessionIdOrderByCreatedAtDesc(Long sessionId);
    List<StrategyAudit> findTop50ByOrderByCreatedAtDesc();
}
