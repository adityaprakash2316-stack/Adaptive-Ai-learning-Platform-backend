package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningStatistics;

import java.util.Objects;

public record StudentProgressInsight(Long studentId, LearningStatistics mastery, LearningStatistics engagement,
                                      LearningStatistics accuracy, LearningAnalyticsScore learningVelocity,
                                      String headline) {

    public StudentProgressInsight {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(mastery, "mastery");
        Objects.requireNonNull(engagement, "engagement");
        Objects.requireNonNull(accuracy, "accuracy");
        Objects.requireNonNull(learningVelocity, "learningVelocity");
        Objects.requireNonNull(headline, "headline");
    }
}
