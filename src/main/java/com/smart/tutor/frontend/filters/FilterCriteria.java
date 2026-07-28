package com.smart.tutor.frontend.filters;

import java.util.Map;
import java.util.Optional;

/**
 * Generic key/value filter bag passed by list endpoints. Kept as a simple map rather than a
 * per-endpoint class hierarchy so new filterable fields can be added on the frontend without a
 * backend change, while {@link #get(String)} still gives controllers/assemblers a typed,
 * null-safe way to read a specific filter when they need one (e.g. {@code learningStyle}).
 */
public record FilterCriteria(Map<String, String> filters) {

    public FilterCriteria {
        filters = filters == null ? Map.of() : Map.copyOf(filters);
    }

    public static FilterCriteria empty() {
        return new FilterCriteria(Map.of());
    }

    public Optional<String> get(String key) {
        return Optional.ofNullable(filters.get(key)).filter(value -> !value.isBlank());
    }

    public boolean has(String key) {
        return get(key).isPresent();
    }
}
