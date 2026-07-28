package com.smart.tutor.decisioncontext.dto;

import com.smart.tutor.decisioncontext.DecisionContextMetadata;
import com.smart.tutor.decisioncontext.ValidationReport;
import com.smart.tutor.decisioncontext.policy.PolicyEvaluationResult;

import java.util.List;

/**
 * Validated Decision Context Response (Chapter 9A).
 *
 * The chapter brief's "Rule Engine Output" section, verbatim: "Instead
 * of Decision, return Validated Context, Satisfied Rules, Failed Rules,
 * Policy Results, Validation Report, Context Metadata." This is exactly
 * that shape -- returned by {@code /api/v1/decision/context/build} and
 * {@code /api/v1/decision/context/validate}, and by nothing else.
 *
 * Deliberately has no "decision" or "action" field of any kind, and
 * never will -- adding one would turn this chapter into Chapter 9B.
 */
public record ValidatedDecisionContextResponse(
        DecisionContextDTO context,
        List<String> satisfiedRules,
        List<String> failedRules,
        PolicyEvaluationResult policyResults,
        ValidationReport validationReport,
        DecisionContextMetadata contextMetadata
) {
}
