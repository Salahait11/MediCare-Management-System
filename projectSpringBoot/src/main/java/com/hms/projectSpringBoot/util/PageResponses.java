package com.hms.projectSpringBoot.util;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Shared pagination helpers — caps page size to mitigate DoS via huge requests.
 */
public final class PageResponses {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private PageResponses() {
    }

    public static Pageable of(Integer page, Integer size) {
        return of(page, size, null, null);
    }

    public static Pageable of(Integer page, Integer size, String sortBy, String direction) {
        int p = page == null || page < 0 ? 0 : page;
        int s = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        if (sortBy != null && !sortBy.isBlank()) {
            Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
            return PageRequest.of(p, s, Sort.by(dir, sortBy.trim()));
        }
        return PageRequest.of(p, s);
    }

    /** Put list + Spring Data page metadata into ApiResponse. */
    public static void putPage(ApiResponse response, String collectionKey, Page<?> page) {
        response.setData(collectionKey, page.getContent());
        putPageMeta(response, page);
    }

    /**
     * Map page content to DTOs before putting into ApiResponse
     * (entities must not leave the service layer).
     */
    public static <E, D> void putPageMapped(
            ApiResponse response,
            String collectionKey,
            Page<E> page,
            java.util.function.Function<E, D> mapper) {
        response.setData(
                collectionKey,
                page.getContent().stream().map(mapper).toList());
        putPageMeta(response, page);
    }

    private static void putPageMeta(ApiResponse response, Page<?> page) {
        response.setData("page", page.getNumber());
        response.setData("size", page.getSize());
        response.setData("totalElements", page.getTotalElements());
        response.setData("totalPages", page.getTotalPages());
        response.setData("first", page.isFirst());
        response.setData("last", page.isLast());
        response.setData("numberOfElements", page.getNumberOfElements());
    }
}
