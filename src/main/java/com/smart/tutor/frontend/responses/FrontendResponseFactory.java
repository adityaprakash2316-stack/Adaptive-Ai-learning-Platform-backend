package com.smart.tutor.frontend.responses;

import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.common.PagedResponse;
import com.smart.tutor.frontend.pagination.PageMetadata;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The one place every frontend controller goes to wrap a payload into a response envelope --
 * keeps {@code ApiResponse.ok(...)} / {@code PagedResponse.of(...)} construction out of the
 * controllers themselves so the wire-shape decision lives in a single, reusable spot.
 */
@Component
public class FrontendResponseFactory {

    public <T> ApiResponse<T> ok(T data) {
        return ApiResponse.ok(data);
    }

    public <T> ApiResponse<T> ok(T data, String message) {
        return ApiResponse.ok(data, message);
    }

    public <T> PagedResponse<T> paged(List<T> content, Page<?> sourcePage) {
        return PagedResponse.of(content, PageMetadata.from(sourcePage));
    }

    public <T> PagedResponse<T> paged(List<T> content, int page, int size, long totalElements) {
        return PagedResponse.of(content, PageMetadata.of(page, size, totalElements));
    }
}
