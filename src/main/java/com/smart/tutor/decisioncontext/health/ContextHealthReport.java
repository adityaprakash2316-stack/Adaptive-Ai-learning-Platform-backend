package com.smart.tutor.decisioncontext.health;

import com.smart.tutor.decisioncontext.DecisionReason;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Context Health Report (Chapter 9A production hardening -- Context
 * Health Engine).
 *
 * The one object {@link ContextHealthService} hands back: the score
 * breakdown, which components were missing, every integrity finding
 * from {@link ContextIntegrityValidator}, and plain-English warning /
 * recommendation messages a dashboard or log line can show as-is.
 * Never contains a decision or action recommendation about the
 * *student* -- "recommendations" here are about the context itself
 * (e.g. "rebuild before use," "student learning profile is stale"),
 * matching every other class in this package's "no Chapter 9B logic"
 * boundary.
 */
public record ContextHealthReport(String contextId, Long studentId, ContextHealthScore score,
                                   ContextCompleteness completeness, List<DecisionReason> integrityFindings,
                                   List<String> warnings, List<String> recommendations, LocalDateTime evaluatedAt) {

    public boolean hasCriticalIntegrityFindings() {
        return integrityFindings.stream().anyMatch(f -> f.severity() == DecisionReason.Severity.CRITICAL);
    }
}
