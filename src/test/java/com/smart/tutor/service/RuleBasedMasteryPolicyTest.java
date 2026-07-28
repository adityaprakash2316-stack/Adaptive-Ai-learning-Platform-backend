package com.smart.tutor.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Locks in the exact behavior that used to be hardcoded inline in
 * TutoringService.updateMastery(): +0.3 on success, -0.1 on failure,
 * clamped to [0.0, 1.0]. If this test ever fails, either the extraction
 * broke something or someone changed the rule without meaning to --
 * either way it should be caught here, not in production.
 */
class RuleBasedMasteryPolicyTest {

    private final RuleBasedMasteryPolicy policy = new RuleBasedMasteryPolicy();

    @Test
    void successIncreasesScoreByPointThree() {
        assertEquals(0.6, policy.nextScore(0.3, true), 1e-9);
    }

    @Test
    void failureDecreasesScoreByPointOne() {
        assertEquals(0.2, policy.nextScore(0.3, false), 1e-9);
    }

    @Test
    void successClampsAtOne() {
        assertEquals(1.0, policy.nextScore(0.9, true), 1e-9);
    }

    @Test
    void failureClampsAtZero() {
        assertEquals(0.0, policy.nextScore(0.05, false), 1e-9);
    }
}
