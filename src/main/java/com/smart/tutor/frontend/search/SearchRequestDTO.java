package com.smart.tutor.frontend.search;

import com.smart.tutor.frontend.filters.FilterCriteria;
import com.smart.tutor.frontend.pagination.PageRequestDTO;
import com.smart.tutor.frontend.sorting.SortRequestDTO;

import java.util.Map;

/**
 * The one request shape every frontend list/search endpoint accepts: an optional free-text
 * query, pagination, sorting, and a filter bag. {@code cursor} is accepted but currently unused --
 * it exists so the wire contract does not need to change again when the pagination package moves
 * from offset-based to cursor-based paging (see {@code pagination-cursor-preparation} in the
 * chapter docs).
 */
public record SearchRequestDTO(String query, PageRequestDTO page, SortRequestDTO sort, FilterCriteria filters,
                                String cursor) {

    public SearchRequestDTO {
        page = page == null ? PageRequestDTO.defaultRequest() : page;
        sort = sort == null ? SortRequestDTO.defaultSort() : sort;
        filters = filters == null ? FilterCriteria.empty() : filters;
    }

    public static SearchRequestDTO of(String query, int page, int size, String sortField, String sortDirection,
                                       Map<String, String> filters) {
        var direction = sortDirection != null && sortDirection.equalsIgnoreCase("DESC")
                ? com.smart.tutor.frontend.sorting.SortDirection.DESC
                : com.smart.tutor.frontend.sorting.SortDirection.ASC;
        return new SearchRequestDTO(query, new PageRequestDTO(page, size), new SortRequestDTO(sortField, direction),
                new FilterCriteria(filters), null);
    }
}
