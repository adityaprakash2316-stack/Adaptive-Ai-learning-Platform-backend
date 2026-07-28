package com.smart.tutor.frontend.projection;

/**
 * Interface-based Spring Data projection used by the student search endpoint. Spring Data
 * generates a SQL query that selects only these columns, instead of hydrating a full {@code
 * Student} entity per row -- the "DTO Projection" / "Batch Fetching" performance requirement for
 * list views that only need summary fields.
 */
public interface StudentSummaryProjection {

    Long getId();

    String getName();

    String getEmail();

    String getLearningStyle();
}
