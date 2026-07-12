package com.hms.projectSpringBoot.util;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PageResponsesTest {

    @Test
    void capsPageSizeAtMax() {
        Pageable p = PageResponses.of(0, 9999);
        assertEquals(PageResponses.MAX_SIZE, p.getPageSize());
        assertEquals(0, p.getPageNumber());
    }

    @Test
    void defaultsSizeAndPage() {
        Pageable p = PageResponses.of(null, null);
        assertEquals(PageResponses.DEFAULT_SIZE, p.getPageSize());
        assertEquals(0, p.getPageNumber());
    }

    @Test
    void negativePageBecomesZero() {
        assertEquals(0, PageResponses.of(-5, 10).getPageNumber());
    }

    @Test
    void putPageWritesMetadata() {
        Page<String> page = new PageImpl<>(List.of("a", "b"), PageResponses.of(1, 2), 5);
        ApiResponse r = new ApiResponse();
        PageResponses.putPage(r, "items", page);
        assertEquals(List.of("a", "b"), r.getData().get("items"));
        assertEquals(1, r.getData().get("page"));
        assertEquals(2, r.getData().get("size"));
        assertEquals(5L, r.getData().get("totalElements"));
        assertEquals(3, r.getData().get("totalPages"));
    }
}
