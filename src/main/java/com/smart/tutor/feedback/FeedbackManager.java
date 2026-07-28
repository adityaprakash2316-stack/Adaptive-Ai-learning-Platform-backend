package com.smart.tutor.feedback;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Feedback Manager (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>"Coordinates feedback delivery" (chapter brief's RESPONSIBILITIES section). Sits directly
 * above {@link ReflectionAnalyzer} and {@link FeedbackGenerator} the way {@code InteractionManager}
 * sits above {@code InteractionAnalyzer} in Chapter 10D: it asks {@link ReflectionAnalyzer} to
 * reflect on the current session, asks {@link FeedbackGenerator} to turn that reflection into
 * worded content, and builds the human-readable {@link ReflectionSummary} that ties the two
 * together. It never decides tutoring strategy, never writes to Memory or the student's profile,
 * and never re-scores anything {@link ReflectionAnalyzer} already scored -- exactly the boundary
 * the brief's IMPORTANT section draws.
 */
@Component
public class FeedbackManager {

    private final ReflectionAnalyzer analyzer;
    private final FeedbackGenerator generator;

    public FeedbackManager(ReflectionAnalyzer analyzer, FeedbackGenerator generator) {
        this.analyzer = analyzer;
        this.generator = generator;
    }

    /**
     * Runs one full feedback pass for {@code context}: reflects on the session, generates worded
     * feedback content from that reflection, and builds the {@link ReflectionSummary} describing
     * it. {@link FeedbackEngine} is expected to call this exactly once per feedback generation.
     */
    public FeedbackDecision process(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        ReflectionProfile profile = analyzer.analyze(context);
        FeedbackGenerator.GeneratedFeedback generated = generator.generate(context, profile);
        ReflectionSummary summary = buildSummary(context, profile);

        return new FeedbackDecision(profile, summary, generated);
    }

    private ReflectionSummary buildSummary(ReflectionContext context, ReflectionProfile profile) {
        String headline = switch (profile.state()) {
            case STRUGGLING -> "This session has been challenging so far -- extra support may help.";
            case DEVELOPING -> "This session is showing early progress.";
            case PROGRESSING -> "This session is going steadily.";
            case PROFICIENT -> "This session is going well.";
            case EXCELLING -> "This session is going excellently.";
        };

        List<String> highlights = new ArrayList<>();
        highlights.add("Interaction score: " + Math.round(profile.interactionScore().value() * 100) + "%");
        highlights.add("Accuracy: " + Math.round(profile.accuracy().value() * 100) + "%");
        highlights.add("Confidence: " + profile.confidence().level().name().toLowerCase());
        highlights.add("Engagement: " + profile.engagement().band().name().toLowerCase());
        highlights.add("Lesson progress: " + Math.round(profile.lessonProgressFraction() * 100) + "%");
        if (context.checkpoint()) {
            highlights.add(context.blockingCheckpoint() ? "At a blocking checkpoint" : "At a checkpoint");
        }

        return ReflectionSummary.of(headline, highlights);
    }

    /**
     * One {@link #process(ReflectionContext)} call's result: the {@link ReflectionProfile}
     * {@link ReflectionAnalyzer} produced, the {@link ReflectionSummary} built from it, and the
     * {@link FeedbackGenerator.GeneratedFeedback} content ready for {@link FeedbackFactory} to
     * assemble into a {@link FeedbackResult}. Bundled the same way {@code
     * InteractionManager.InteractionDecision} bundles an evaluation, summary, and state in
     * Chapter 10D -- {@link FeedbackEngine} needs all three to hand off to {@link FeedbackFactory}.
     */
    public record FeedbackDecision(ReflectionProfile profile, ReflectionSummary summary,
                                    FeedbackGenerator.GeneratedFeedback generated) {

        public FeedbackDecision {
            Objects.requireNonNull(profile, "profile");
            Objects.requireNonNull(summary, "summary");
            Objects.requireNonNull(generated, "generated");
        }
    }
}
