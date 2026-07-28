package com.smart.tutor.reflection.event;

public record ReflectionGeneratedEvent(String reflectionId, Long studentId, double reflectionScoreValue) {
}
