package com.smart.tutor.frontend.common;

import com.smart.tutor.frontend.pagination.PageMetadata;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record PagedResponse<T>(boolean success, List<T> data, PageMetadata page, LocalDateTime timestamp) {

    public PagedResponse {
        data = data == null ? List.of() : List.copyOf(data);
        Objects.requireNonNull(page, "page");
    }

    public static <T> PagedResponse<T> of(List<T> data, PageMetadata page) {
        return new PagedResponse<>(true, data, page, LocalDateTime.now());
    }
}
