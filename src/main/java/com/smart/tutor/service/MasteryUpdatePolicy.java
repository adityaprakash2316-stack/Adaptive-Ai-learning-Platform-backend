package com.smart.tutor.service;

/**
 * Decides how a verified session outcome moves a student's mastery score
 * for a concept. Pulled out of TutoringService so the update rule can be
 * swapped (rule-based today, model-based once the Neural Network /
 * Behavior Prediction Engine exists) without ever touching the state
 * machine or transaction boundary in TutoringService again.
 *
 * Contract: implementations must be pure with respect to the inputs given
 * -- no side effects, no persistence. TutoringService owns saving the
 * result; policies only compute the new score.
 */
public interface MasteryUpdatePolicy {

    /**
     * @param currentScore   the student's current mastery score for this concept (0.0-1.0)
     * @param succeeded      whether the session ended in a verified MASTERED outcome
     * @return the new mastery score, clamped to [0.0, 1.0]
     */
    double nextScore(double currentScore, boolean succeeded);
}
