package com.smart.tutor.personalization;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class PersonalizationFactory {

    public PersonalizationProfile build(Long studentId, PersonalizationContext context,
                                         PersonalizationEngine.Outcome outcome) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(outcome, "outcome");

        PersonalizationResult result = outcome.result();
        String profileId = "personalization-" + studentId + "-" + System.currentTimeMillis();

        double overallConfidenceValue = List.of(
                        result.learningStyle().confidence().value(),
                        result.studyPattern().confidence().value(),
                        result.pace().confidence().value(),
                        result.revision().confidence().value(),
                        result.interaction().confidence().value())
                .stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        PersonalizationConfidence overallConfidence = PersonalizationConfidence.of(overallConfidenceValue);

        PersonalizationSummary summary = buildSummary(context, result, overallConfidence);

        return PersonalizationProfile.of(
                profileId,
                studentId,
                result.learningStyle().style().name(),
                result.pace().pace().name(),
                (int) Math.round(result.studyPattern().averageSessionDurationMinutes()),
                result.preferredDifficulty().name(),
                result.interaction().explanationStyle().name(),
                result.learningStyle().style().name(),
                result.revision().frequency().name(),
                result.interaction().assessmentStyle().name(),
                result.interaction().interactionStyle().name(),
                result.interaction().motivationPattern().name(),
                overallConfidence,
                result.preferences(),
                result.insights(),
                summary);
    }

    private PersonalizationSummary buildSummary(PersonalizationContext context, PersonalizationResult result,
                                                 PersonalizationConfidence overallConfidence) {
        String headline = "Personalization profile for student " + context.studentId() + " based on "
                + context.tutorSessions().size() + " session(s) and " + context.interactions().size()
                + " interaction(s).";

        List<String> highlights = new ArrayList<>();
        highlights.add("Learning style: " + result.learningStyle().style());
        highlights.add("Pace: " + result.pace().pace());
        highlights.add("Difficulty: " + result.preferredDifficulty());
        highlights.add("Revision frequency: " + result.revision().frequency());
        highlights.add("Interaction style: " + result.interaction().interactionStyle());
        highlights.add("Overall confidence: " + overallConfidence.band());

        return PersonalizationSummary.of(headline, highlights);
    }
}
