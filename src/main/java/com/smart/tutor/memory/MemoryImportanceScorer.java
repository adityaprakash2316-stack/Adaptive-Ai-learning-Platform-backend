package com.smart.tutor.memory;

import com.smart.tutor.memory.model.MemoryEventType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Component
public class MemoryImportanceScorer {

    private static final Map<MemoryEventType, Double> BASE_WEIGHTS = Map.of(
            MemoryEventType.ACHIEVEMENT, 0.90,
            MemoryEventType.WEAK_AREA_IDENTIFIED, 0.80,
            MemoryEventType.MISTAKE_MADE, 0.75,
            MemoryEventType.STRONG_AREA_IDENTIFIED, 0.70,
            MemoryEventType.PREFERENCE_OBSERVED, 0.60,
            MemoryEventType.PLAN_GENERATED, 0.40,
            MemoryEventType.TOPIC_TAUGHT, 0.30
    );

    private static final double HALF_LIFE_DAYS = 60.0;

    public double baseImportance(MemoryEventType eventType) {
        return BASE_WEIGHTS.getOrDefault(eventType, 0.60);
    }

    public double effectiveImportance(double baseImportance, LocalDateTime createdAt, LocalDateTime now) {
        long ageDays = Math.max(0, ChronoUnit.DAYS.between(createdAt, now));
        double decay = Math.pow(0.5, ageDays / HALF_LIFE_DAYS);
        return baseImportance * decay;
    }
}

