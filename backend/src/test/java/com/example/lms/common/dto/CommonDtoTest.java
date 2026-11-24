package com.example.lms.common.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommonDtoTest {

    @Test
    @DisplayName("Should test ApiResponse constructors, getters, setters, and static helpers")
    void testApiResponse() {
        ApiResponse<String> resp1 = ApiResponse.success("Hello");
        assertTrue(resp1.isSuccess());
        assertEquals("Hello", resp1.getData());
        assertNotNull(resp1.getTimestamp());

        ApiResponse<Integer> resp2 = ApiResponse.error("Failed");
        assertFalse(resp2.isSuccess());
        assertEquals("Failed", resp2.getMessage());
        assertNull(resp2.getData());

        ApiResponse<Object> resp3 = new ApiResponse<>();
        resp3.setSuccess(true);
        resp3.setMessage("Msg");
        resp3.setData(123);
        resp3.setTimestamp("2026-01-01T00:00:00Z");

        assertTrue(resp3.isSuccess());
        assertEquals("Msg", resp3.getMessage());
        assertEquals(123, resp3.getData());
        assertEquals("2026-01-01T00:00:00Z", resp3.getTimestamp());
    }

    @Test
    @DisplayName("Should test PageResponse constructors, getters, and setters")
    void testPageResponse() {
        PageResponse<String> page = new PageResponse<>(List.of("A", "B"), 0, 10, 2L, 1, true);
        assertEquals(2, page.getContent().size());
        assertEquals(0, page.getPageNumber());
        assertEquals(10, page.getPageSize());
        assertEquals(2L, page.getTotalElements());
        assertEquals(1, page.getTotalPages());
        assertTrue(page.isLast());

        PageResponse<String> empty = new PageResponse<>();
        empty.setContent(List.of("C"));
        empty.setPageNumber(1);
        empty.setPageSize(20);
        empty.setTotalElements(50L);
        empty.setTotalPages(3);
        empty.setLast(false);

        assertEquals(1, empty.getContent().size());
        assertEquals(1, empty.getPageNumber());
        assertEquals(20, empty.getPageSize());
        assertEquals(50L, empty.getTotalElements());
        assertEquals(3, empty.getTotalPages());
        assertFalse(empty.isLast());
    }
}
