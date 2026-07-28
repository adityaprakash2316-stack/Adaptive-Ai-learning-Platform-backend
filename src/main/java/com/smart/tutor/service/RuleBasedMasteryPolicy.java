package com.smart.tutor.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Today's mastery update rule, unchanged: +0.3 on a verified MASTERED
 * outcome, -0.1 otherwise, clamped to [0.0, 1.0]. Marked @Primary so
 * existing behavior is preserved by default; a future
 * ModelBasedMasteryPolicy (Phase 12 of the roadmap) can be activated via
 * @Qualifier or a config property without this class changing.
 */
@Primary
@Component
@Qualifier("ruleBased")
public class RuleBasedMasteryPolicy implements MasteryUpdatePolicy {

    private static final double MASTERY_GAIN = 0.3;
    private static final double MASTERY_LOSS = 0.1;

    @Override
    public double nextScore(double currentScore, boolean succeeded) {
        double updated = succeeded ? currentScore + MASTERY_GAIN : currentScore - MASTERY_LOSS;
        return Math.max(0.0, Math.min(1.0, updated));
    }
}
