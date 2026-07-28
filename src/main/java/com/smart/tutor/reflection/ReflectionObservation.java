package com.smart.tutor.reflection;

import java.util.Objects;

public record ReflectionObservation(Type type, String description, String relatedDimension) {

    public ReflectionObservation {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
    }

    public static ReflectionObservation of(Type type, String description, String relatedDimension) {
        return new ReflectionObservation(type, description, relatedDimension);
    }

    public enum Type { STRENGTH, WEAKNESS, IMPROVEMENT_OPPORTUNITY }
}
