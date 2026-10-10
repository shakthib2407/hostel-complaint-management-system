package com.hostel.complaint.ml;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Natural Language Processing (NLP) text preprocessor for hostel complaint descriptions.
 * 
 * Performs:
 * 1. Lowercase normalization
 * 2. Unnecessary punctuation and special character removal
 * 3. Tokenization into word sequences
 * 4. Stop word removal (filtering noise words)
 * 5. Short token filtering (length >= 2)
 * 
 * Demonstrates OOP Encapsulation and Data Pipeline design.
 */
public class TextPreprocessor {

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are",
            "as", "at", "be", "because", "been", "before", "being", "below", "between", "both", "but",
            "by", "could", "did", "do", "does", "doing", "down", "during", "each", "few", "for", "from",
            "further", "had", "has", "have", "having", "he", "her", "here", "hers", "herself", "him",
            "himself", "his", "how", "i", "if", "in", "into", "is", "it", "its", "itself", "me", "more",
            "most", "my", "myself", "of", "off", "on", "once", "only", "or", "other", "ought", "our",
            "ours", "ourselves", "out", "over", "own", "same", "she", "should", "so", "some", "such",
            "than", "that", "the", "their", "theirs", "them", "themselves", "then", "there", "these",
            "they", "this", "those", "through", "to", "too", "under", "until", "up", "very", "was",
            "we", "were", "what", "when", "where", "which", "while", "who", "whom", "why", "with",
            "you", "your", "yours", "yourself", "yourselves"
    ));

    public TextPreprocessor() {
    }

    /**
     * Cleans, normalizes, and tokenizes input complaint text.
     *
     * @param rawText Raw user text from complaint title and description
     * @return List of normalized tokens ready for feature extraction
     */
    public List<String> tokenize(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // Step 1: Lowercase conversion
        String text = rawText.toLowerCase(Locale.ENGLISH);

        // Step 2: Remove punctuation and non-alphanumeric characters (keep letters and digits)
        text = text.replaceAll("[^a-z0-9\\s]", " ");

        // Step 3: Tokenization by whitespace
        String[] rawTokens = text.split("\\s+");
        List<String> tokens = new ArrayList<>();

        // Step 4: Stop word removal & minimal length filtering
        for (String token : rawTokens) {
            String trimmed = token.trim();
            if (trimmed.length() >= 2 && !STOP_WORDS.contains(trimmed)) {
                tokens.add(trimmed);
            }
        }

        return tokens;
    }

    /**
     * Helper to join tokens back into a cleaned text representation.
     */
    public String cleanText(String rawText) {
        List<String> tokens = tokenize(rawText);
        return String.join(" ", tokens);
    }
}
