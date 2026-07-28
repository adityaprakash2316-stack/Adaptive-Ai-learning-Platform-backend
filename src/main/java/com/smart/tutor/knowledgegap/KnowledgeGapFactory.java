package com.smart.tutor.knowledgegap;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
public class KnowledgeGapFactory {

    public KnowledgeGapReport build(Long studentId, KnowledgeGapContext context, KnowledgeGapResult result) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(result, "result");

        KnowledgeGapProfile profile = result.profile();
        String gapId = "gap-" + studentId + "-" + System.currentTimeMillis();

        List<String> recommendedRevisionAreas = buildRevisionAreas(profile);
        KnowledgeGapSummary summary = buildSummary(context, profile);

        return KnowledgeGapReport.of(
                gapId,
                studentId,
                profile.missingConcepts(),
                profile.weakConcepts(),
                profile.prerequisiteGaps(),
                profile.masteryGaps(),
                profile.forgottenConcepts(),
                profile.revisionNeeds(),
                profile.dependencyFindings(),
                profile.overallSeverity(),
                profile.overallConfidence(),
                recommendedRevisionAreas,
                summary);
    }

    private List<String> buildRevisionAreas(KnowledgeGapProfile profile) {
        Set<String> areas = new LinkedHashSet<>();
        profile.weakConcepts().forEach(gap -> areas.add(gap.conceptName()));
        profile.prerequisiteGaps().forEach(gap -> areas.add(gap.conceptName()));
        profile.masteryGaps().forEach(gap -> areas.add(gap.conceptName()));
        profile.forgottenConcepts().forEach(gap -> areas.add(gap.conceptName()));
        return List.copyOf(areas);
    }

    private KnowledgeGapSummary buildSummary(KnowledgeGapContext context, KnowledgeGapProfile profile) {
        int totalGaps = profile.missingConcepts().size() + profile.weakConcepts().size()
                + profile.prerequisiteGaps().size() + profile.masteryGaps().size()
                + profile.forgottenConcepts().size() + profile.revisionNeeds().size();

        String headline = "Knowledge gap report for student " + context.studentId() + " identified " + totalGaps
                + " gap(s) across " + profile.missingConcepts().size() + " missing, "
                + profile.weakConcepts().size() + " weak, " + profile.prerequisiteGaps().size()
                + " prerequisite, " + profile.masteryGaps().size() + " mastery, and "
                + profile.forgottenConcepts().size() + " forgotten concept area(s).";

        List<String> highlights = new ArrayList<>();
        highlights.add("Severity: " + profile.overallSeverity().band());
        highlights.add("Confidence: " + profile.overallConfidence().band());
        if (!profile.prerequisiteGaps().isEmpty()) {
            highlights.add("Top prerequisite gap: " + profile.prerequisiteGaps().get(0).conceptName());
        }
        if (!profile.weakConcepts().isEmpty()) {
            highlights.add("Top weak concept: " + profile.weakConcepts().get(0).conceptName());
        }
        if (!profile.dependencyFindings().isEmpty()) {
            highlights.add("Dependency findings: " + profile.dependencyFindings().size());
        }

        return KnowledgeGapSummary.of(headline, highlights);
    }
}
