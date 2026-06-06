package com.barber.ai.service;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HairstyleServiceTest {

    private final HairstyleService hairstyleService = new HairstyleService();

    @Test
    void testRecommendForRoundFace() {
        List<Map<String, String>> result = hairstyleService.recommend("ROUND", "THICK", "SHORT");
        assertEquals(2, result.size());
        assertTrue(result.get(0).get("name").contains("Textured Crop") || result.get(0).get("name").contains("Quiff"));
    }

    @Test
    void testRecommendForSquareFace() {
        List<Map<String, String>> result = hairstyleService.recommend("square", "WAVY", "MEDIUM");
        assertTrue(result.get(0).get("name").contains("Buzz Cut"));
    }
}
