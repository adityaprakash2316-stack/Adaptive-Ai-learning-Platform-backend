package com.smart.tutor.frontend.pagination;

import org.springframework.data.domain.Page;

public record PageMetadata(int page, int size, long totalElements, int totalPages, boolean hasNext,
                            boolean hasPrevious) {

    public static PageMetadata from(Page<?> page) {
        return new PageMetadata(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                page.hasNext(), page.hasPrevious());
    }

    public static PageMetadata of(int page, int size, long totalElements) {
        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        boolean hasNext = (long) (page + 1) * size < totalElements;
        boolean hasPrevious = page > 0;
        return new PageMetadata(page, size, totalElements, totalPages, hasNext, hasPrevious);
    }
}
