package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class PersonalizationAnalyzer {

    private final LearningStyleAnalyzer learningStyleAnalyzer;
    private final StudyPatternAnalyzer studyPatternAnalyzer;
    private final PacePreferenceAnalyzer paceAnalyzer;
    private final RevisionPreferenceAnalyzer revisionAnalyzer;
    private final InteractionPreferenceAnalyzer interactionAnalyzer;

    public PersonalizationAnalyzer(LearningStyleAnalyzer learningStyleAnalyzer,
                                    StudyPatternAnalyzer studyPatternAnalyzer,
                                    PacePreferenceAnalyzer paceAnalyzer,
                                    RevisionPreferenceAnalyzer revisionAnalyzer,
                                    InteractionPreferenceAnalyzer interactionAnalyzer) {
        this.learningStyleAnalyzer = learningStyleAnalyzer;
        this.studyPatternAnalyzer = studyPatternAnalyzer;
        this.paceAnalyzer = paceAnalyzer;
        this.revisionAnalyzer = revisionAnalyzer;
        this.interactionAnalyzer = interactionAnalyzer;
    }

    public PersonalizationResult analyze(PersonalizationContext context) {
        Objects.requireNonNull(context, "context");

        LearningStyleAnalyzer.Result learningStyle = learningStyleAnalyzer.analyze(context);
        StudyPatternAnalyzer.Result studyPattern = studyPatternAnalyzer.analyze(context);
        PacePreferenceAnalyzer.Result pace = paceAnalyzer.analyze(context);
        RevisionPreferenceAnalyzer.Result revision = revisionAnalyzer.analyze(context);
        InteractionPreferenceAnalyzer.Result interaction = interactionAnalyzer.analyze(context);
        Difficulty difficulty = deriveDifficulty(context);

        List<PersonalizationPreference> preferences = buildPreferences(learningStyle, studyPattern, pace, revision,
                interaction, difficulty);
        List<PersonalizationInsight> insights = buildInsights(context, learningStyle, studyPattern, pace, revision,
                interaction);

        return new PersonalizationResult(learningStyle, studyPattern, pace, revision, interaction, difficulty,
                preferences, insights);
    }

    private Difficulty deriveDifficulty(PersonalizationContext context) {
        int highCount = 0;
        int lowCount = 0;
        for (var band : List.of(context.analyticsMasteryBand(), context.analyticsAccuracyBand())) {
            if (band.name().equals("HIGH")) {
                highCount++;
            } else if (band.name().equals("LOW")) {
                lowCount++;
            }
        }
        if (highCount == 2) {
            return Difficulty.CHALLENGING;
        }
        if (lowCount == 2) {
            return Difficulty.FOUNDATIONAL;
        }
        return Difficulty.BALANCED;
    }

    private List<PersonalizationPreference> buildPreferences(LearningStyleAnalyzer.Result learningStyle,
                                                               StudyPatternAnalyzer.Result studyPattern,
                                                               PacePreferenceAnalyzer.Result pace,
                                                               RevisionPreferenceAnalyzer.Result revision,
                                                               InteractionPreferenceAnalyzer.Result interaction,
                                                               Difficulty difficulty) {
        List<PersonalizationPreference> preferences = new ArrayList<>();
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.LEARNING_STYLE,
                learningStyle.style().name(), learningStyle.confidence(),
                "Derived from lesson-type distribution and favorite example type."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.PACE,
                pace.pace().name(), pace.confidence(),
                "Derived from response time, completion percentage, hint usage, and attempts."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.SESSION_DURATION,
                String.valueOf(Math.round(studyPattern.averageSessionDurationMinutes())), studyPattern.confidence(),
                "Derived from average tutor session duration."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.DIFFICULTY,
                difficulty.name(), learningStyle.confidence(),
                "Derived from mastery and accuracy analytics bands."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.EXPLANATION_STYLE,
                interaction.explanationStyle().name(), interaction.confidence(),
                "Derived from average interaction confidence."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.EXAMPLE_TYPE,
                learningStyle.style().name(), learningStyle.confidence(),
                "Derived from favorite example type and dominant lesson type."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.REVISION_FREQUENCY,
                revision.frequency().name(), revision.confidence(),
                "Derived from average gap between tutor sessions."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.ASSESSMENT_STYLE,
                interaction.assessmentStyle().name(), interaction.confidence(),
                "Derived from lesson-type mix across interactions."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.INTERACTION_STYLE,
                interaction.interactionStyle().name(), interaction.confidence(),
                "Derived from average engagement and participation scores."));
        preferences.add(PersonalizationPreference.of(PersonalizationPreference.Dimension.MOTIVATION_PATTERN,
                interaction.motivationPattern().name(), interaction.confidence(),
                "Derived from motivation and persistence scores."));
        return preferences;
    }

    private List<PersonalizationInsight> buildInsights(PersonalizationContext context,
                                                         LearningStyleAnalyzer.Result learningStyle,
                                                         StudyPatternAnalyzer.Result studyPattern,
                                                         PacePreferenceAnalyzer.Result pace,
                                                         RevisionPreferenceAnalyzer.Result revision,
                                                         InteractionPreferenceAnalyzer.Result interaction) {
        List<PersonalizationInsight> insights = new ArrayList<>();

        insights.add(PersonalizationInsight.of(PersonalizationInsight.Type.DOMINANT_LEARNING_STYLE,
                "This student's learning style leans " + learningStyle.style().name().toLowerCase() + ".",
                learningStyle.style().name()));
        insights.add(PersonalizationInsight.of(PersonalizationInsight.Type.PREFERRED_PACE,
                "This student tends to work at a " + pace.pace().name().toLowerCase() + " pace.",
                pace.pace().name()));

        if (studyPattern.consistencyScore() >= 0.6) {
            insights.add(PersonalizationInsight.of(PersonalizationInsight.Type.STUDY_CONSISTENCY,
                    "Study sessions follow a consistent schedule.", null));
        } else if (context.tutorSessions().size() >= 3) {
            insights.add(PersonalizationInsight.of(PersonalizationInsight.Type.STUDY_CONSISTENCY,
                    "Study sessions occur at irregular intervals.", null));
        }

        insights.add(PersonalizationInsight.of(PersonalizationInsight.Type.REVISION_HABIT,
                "This student's revision pattern is best described as " + revision.frequency().name().toLowerCase()
                        + ".", revision.frequency().name()));

        insights.add(PersonalizationInsight.of(PersonalizationInsight.Type.MOTIVATION_SIGNAL,
                "Motivation pattern observed: " + interaction.motivationPattern().name().toLowerCase() + ".",
                interaction.motivationPattern().name()));

        insights.add(PersonalizationInsight.of(PersonalizationInsight.Type.INTERACTION_PATTERN,
                "Preferred interaction style is " + interaction.interactionStyle().name().toLowerCase() + ".",
                interaction.interactionStyle().name()));

        if (context.interactions().isEmpty() && context.tutorSessions().isEmpty()) {
            insights.add(PersonalizationInsight.of(PersonalizationInsight.Type.PROFILE_CONFIDENCE_NOTE,
                    "Profile confidence is low due to limited interaction history.", null));
        }

        return insights;
    }

    public enum Difficulty { FOUNDATIONAL, BALANCED, CHALLENGING }
}
