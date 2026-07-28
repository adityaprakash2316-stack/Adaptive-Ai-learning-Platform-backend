package com.smart.tutor.frontend.viewmodel;

public record LearningSummaryViewModel(double masteryPercent, int streakDays, int totalTimeMinutes,
                                        String learningReadiness) {
}
