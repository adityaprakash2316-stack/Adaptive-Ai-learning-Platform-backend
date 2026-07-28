package com.smart.tutor.frontend.viewmodel;

public record StatisticsSummaryViewModel(long totalLessonsDelivered, double averageMastery,
                                          int learningStreakDays) {
}
