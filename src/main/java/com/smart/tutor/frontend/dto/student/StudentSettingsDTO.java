package com.smart.tutor.frontend.dto.student;

public record StudentSettingsDTO(Long studentId, String learningStyle, String preferredPace,
                                  int preferredSessionDurationMinutes, String preferredDifficulty,
                                  String preferredExplanationStyle, String preferredRevisionFrequency,
                                  String preferredInteractionStyle) {
}
