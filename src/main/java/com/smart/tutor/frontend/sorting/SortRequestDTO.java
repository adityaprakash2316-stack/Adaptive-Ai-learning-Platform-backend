package com.smart.tutor.frontend.sorting;

import org.springframework.data.domain.Sort;

public record SortRequestDTO(String field, SortDirection direction) {

    public SortRequestDTO {
        if (field == null || field.isBlank()) {
            field = "id";
        }
        if (direction == null) {
            direction = SortDirection.ASC;
        }
    }

    public static SortRequestDTO defaultSort() {
        return new SortRequestDTO("id", SortDirection.ASC);
    }

    public Sort toSort() {
        return direction == SortDirection.DESC ? Sort.by(field).descending() : Sort.by(field).ascending();
    }
}
