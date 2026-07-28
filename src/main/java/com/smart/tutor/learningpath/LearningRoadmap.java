package com.smart.tutor.learningpath;

import java.util.List;
import java.util.Objects;

public record LearningRoadmap(String roadmapId, Long studentId, List<RoadmapStage> stages,
                               RoadmapSummary summary) {

    public LearningRoadmap {
        Objects.requireNonNull(roadmapId, "roadmapId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(summary, "summary");
        stages = stages == null ? List.of() : List.copyOf(stages);
    }

    public static LearningRoadmap of(String roadmapId, Long studentId, List<RoadmapStage> stages,
                                      RoadmapSummary summary) {
        return new LearningRoadmap(roadmapId, studentId, stages, summary);
    }
}
