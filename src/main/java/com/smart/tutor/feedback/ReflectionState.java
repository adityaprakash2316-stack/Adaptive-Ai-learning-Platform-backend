package com.smart.tutor.feedback;
/**
 * Reflection State (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>The qualitative band {@link ReflectionAnalyzer} classifies {@link
 * ReflectionProfile#currentSessionPerformance()} into -- one layer above the plain {@code
 * InteractionScore.ScoreBand} three-way split (Chapter 10D), since a whole-session reflection
 * snapshot needs a wider vocabulary than a single interaction's LOW/MEDIUM/HIGH band before
 * {@link FeedbackGenerator} can pick a tone and a {@code FeedbackResult.FeedbackType} from it.
 *
 * <p>Distinct from {@code InteractionEvaluation.CorrectnessLevel}: correctness describes one
 * response; {@code ReflectionState} describes how the <em>current tutoring session</em> is going
 * so far, rolled up from every reflected signal in {@link ReflectionProfile} -- interaction
 * score, accuracy, confidence, engagement, participation, and lesson progress. Never persisted
 * against the student's permanent profile (see the chapter brief's IMPORTANT section) -- it is
 * recomputed fresh on every {@link ReflectionAnalyzer#analyze(ReflectionContext)} call from
 * this-session-only signals, exactly the same "assessment discarded outside this call" posture
 * {@code InteractionEvaluation}'s own docs describe for Chapter 10D.
 *
 * <p>Thresholds banding {@link ReflectionProfile#currentSessionPerformance()} into these five
 * values are {@link ReflectionAnalyzer}'s own documented default, flagged for verification
 * against real session data once it exists -- the same graceful-default posture {@code
 * InteractionScore}'s own LOW/MEDIUM/HIGH thresholds took in Chapter 10D.
 */
public enum ReflectionState {
    /** Session performance is low across most reflected signals -- accuracy, confidence, and/or
     * engagement are each struggling on their own terms. */
    STRUGGLING,
    /** Some reflected signals are improving but the session as a whole has not yet found a
     * steady footing -- e.g. accuracy climbing while confidence stays low, or vice versa. */
    DEVELOPING,
    /** A solid, middle-of-the-road session -- no single signal is a concern, none is a standout. */
    PROGRESSING,
    /** Most reflected signals are strong; the student is handling this session's material
     * comfortably with only minor gaps. */
    PROFICIENT,
    /** Every reflected signal is strong -- high accuracy, high confidence, high engagement and
     * participation, and steady lesson progress. */
    EXCELLING
}
