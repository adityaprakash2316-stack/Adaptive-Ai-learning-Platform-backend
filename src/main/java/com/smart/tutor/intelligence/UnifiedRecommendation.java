package com.smart.tutor.intelligence;

import java.util.List;
import java.util.Objects;

public record UnifiedRecommendation(String nextLesson, String difficultyAdjustment, String revisionStrategy,
                                     List<String> personalizedExercises, List<String> interventionSuggestions,
                                     String teacherRecommendation, String source) {

    public UnifiedRecommendation {
        personalizedExercises = personalizedExercises == null ? List.of() : List.copyOf(personalizedExercises);
        interventionSuggestions = interventionSuggestions == null ? List.of() : List.copyOf(interventionSuggestions);
        Objects.requireNonNull(source, "source");
    }
}
