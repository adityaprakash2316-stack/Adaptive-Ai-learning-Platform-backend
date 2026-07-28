package com.smart.tutor.frontend.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

/**
 * Query-parameter-bound request for {@code GET /api/frontend/student/search}. Kept separate from
 * {@link com.smart.tutor.frontend.search.SearchRequestDTO} so validation constraints live on the
 * wire-facing request type, not on the internal search value object every other assembler also
 * builds.
 */
public class SearchStudentsRequest {

    private String query;

    @Min(value = 0, message = "page must be >= 0")
    private int page = 0;

    @Min(value = 1, message = "size must be >= 1")
    @Max(value = 100, message = "size must be <= 100")
    private int size = 20;

    private String sortBy = "id";

    @Pattern(regexp = "ASC|DESC|asc|desc", message = "sortDirection must be ASC or DESC")
    private String sortDirection = "ASC";

    private String learningStyle;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }

    public String getLearningStyle() {
        return learningStyle;
    }

    public void setLearningStyle(String learningStyle) {
        this.learningStyle = learningStyle;
    }
}
