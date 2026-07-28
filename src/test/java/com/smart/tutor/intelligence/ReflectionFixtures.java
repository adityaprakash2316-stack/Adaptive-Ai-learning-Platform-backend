package com.smart.tutor.intelligence;

import com.smart.tutor.reflection.ReflectionConfidence;
import com.smart.tutor.reflection.ReflectionReport;
import com.smart.tutor.reflection.ReflectionScore;
import com.smart.tutor.reflection.ReflectionSummary;

import java.time.LocalDateTime;
import java.util.List;

public final class ReflectionFixtures {

    private ReflectionFixtures() {
    }

    public static ReflectionReport report(Long studentId) {
        return new ReflectionReport("refl-1", studentId,
                ReflectionScore.of(0.7), ReflectionScore.of(0.7), ReflectionScore.of(0.7), ReflectionScore.of(0.7),
                ReflectionScore.of(0.7), ReflectionScore.of(0.7), ReflectionScore.of(0.7), List.of(), List.of(),
                List.of(), ReflectionConfidence.of(0.6), List.of(),
                new ReflectionSummary("Reflection headline", List.of()), LocalDateTime.now());
    }
}
