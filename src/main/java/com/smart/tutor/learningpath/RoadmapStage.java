package com.smart.tutor.learningpath;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record RoadmapStage(int stageOrder, String stageName, List<String> concepts, List<LearningPath> paths,
                            LocalDate startDate, LocalDate endDate) {

    public RoadmapStage {
        Objects.requireNonNull(stageName, "stageName");
        Objects.requireNonNull(startDate, "startDate");
        Objects.requireNonNull(endDate, "endDate");
        if (stageOrder < 1) {
            throw new IllegalArgumentException("stageOrder must be >= 1");
        }
        concepts = concepts == null ? List.of() : List.copyOf(concepts);
        paths = paths == null ? List.of() : List.copyOf(paths);
    }

    public static RoadmapStage of(int stageOrder, String stageName, List<String> concepts, List<LearningPath> paths,
                                   LocalDate startDate, LocalDate endDate) {
        return new RoadmapStage(stageOrder, stageName, concepts, paths, startDate, endDate);
    }
}
