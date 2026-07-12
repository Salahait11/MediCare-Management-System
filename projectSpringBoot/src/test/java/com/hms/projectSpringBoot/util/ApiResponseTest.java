package com.hms.projectSpringBoot.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {

    @Test
    void success_marksSuccessfulAndSetsMessage() {
        ApiResponse res = new ApiResponse();
        res.success("ok");
        assertTrue(res.isSuccessful());
        assertEquals("ok", res.getMessage());
    }

    @Test
    void error_marksFailedAndReturnsSelf() {
        ApiResponse res = new ApiResponse();
        ApiResponse same = res.error("boom");
        assertSame(res, same);
        assertFalse(res.isSuccessful());
        assertEquals("boom", res.getMessage());
    }

    @Test
    void setData_lazyInitializesMap() {
        ApiResponse res = new ApiResponse();
        res.setData("kpis", 12);
        assertNotNull(res.getData());
        assertEquals(12, res.getData().get("kpis"));
    }
}
