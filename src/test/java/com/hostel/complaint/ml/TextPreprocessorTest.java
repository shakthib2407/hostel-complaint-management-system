package com.hostel.complaint.ml;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TextPreprocessor Unit Tests")
public class TextPreprocessorTest {

    private TextPreprocessor preprocessor;

    @BeforeEach
    public void setUp() {
        preprocessor = new TextPreprocessor();
    }

    @Test
    @DisplayName("Should convert text to lowercase and remove punctuation")
    public void testPunctuationAndLowercase() {
        String input = "Water is LEAKING from bathroom tap!!! Urgent fix needed.";
        List<String> tokens = preprocessor.tokenize(input);

        assertTrue(tokens.contains("water"), "Should contain 'water'");
        assertTrue(tokens.contains("leaking"), "Should contain 'leaking'");
        assertTrue(tokens.contains("bathroom"), "Should contain 'bathroom'");
        assertTrue(tokens.contains("tap"), "Should contain 'tap'");
        assertTrue(tokens.contains("urgent"), "Should contain 'urgent'");
        assertFalse(tokens.contains("is"), "Stop word 'is' should be removed");
        assertFalse(tokens.contains("from"), "Stop word 'from' should be removed");
    }

    @Test
    @DisplayName("Should handle null and empty strings gracefully")
    public void testEmptyAndNull() {
        assertTrue(preprocessor.tokenize(null).isEmpty(), "Null input should return empty list");
        assertTrue(preprocessor.tokenize("   ").isEmpty(), "Whitespace input should return empty list");
    }

    @Test
    @DisplayName("Should filter out single character tokens")
    public void testSingleCharFiltering() {
        String input = "a b c fan d e switch";
        List<String> tokens = preprocessor.tokenize(input);
        assertTrue(tokens.contains("fan"));
        assertTrue(tokens.contains("switch"));
        assertFalse(tokens.contains("b"));
        assertFalse(tokens.contains("c"));
    }
}
