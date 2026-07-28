package com.smart.tutor.learningpath;

import java.util.Objects;

public record MilestoneProgress(String milestoneId, double percentComplete, boolean achieved) {

    public MilestoneProgress {
        Objects.requireNonNull(milestoneId, "milestoneId");
        percentComplete = Math.max(0.0, Math.min(100.0, percentComplete));
    }

    public static MilestoneProgress of(String milestoneId, double percentComplete, boolean achieved) {
        return new MilestoneProgress(milestoneId, percentComplete, achieved);
    }
}
