package com.smart.tutor.adaptation;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class KnowledgeGraphUpdater {

    public GraphChanges update(AdaptationContext context, AdaptationProfile profile) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(profile, "profile");

        return new GraphChanges(
                context.studentId(),
                profile.strengths(),
                profile.improvementAreas(),
                profile.strengths().size() + profile.improvementAreas().size());
    }

    public record GraphChanges(
            Long studentId,
            List<String> conceptsReinforced,
            List<String> conceptsFlaggedWeak,
            int edgesTouched) {
    }
}
