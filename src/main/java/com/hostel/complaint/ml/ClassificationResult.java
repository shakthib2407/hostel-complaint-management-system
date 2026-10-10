package com.hostel.complaint.ml;

import java.util.Collections;
import java.util.Map;

/**
 * Encapsulates the output of a Machine Learning text classification prediction.
 * Holds predicted category, confidence score, and posterior class probabilities.
 */
public class ClassificationResult {

    private final String category;
    private final double confidence;
    private final Map<String, Double> classProbabilities;

    public ClassificationResult(String category, double confidence, Map<String, Double> classProbabilities) {
        this.category = category;
        this.confidence = confidence;
        this.classProbabilities = classProbabilities != null ? 
                Collections.unmodifiableMap(classProbabilities) : Collections.emptyMap();
    }

    public String getCategory() {
        return category;
    }

    public double getConfidence() {
        return confidence;
    }

    public String getFormattedConfidence() {
        return String.format("%.2f%%", confidence * 100);
    }

    public Map<String, Double> getClassProbabilities() {
        return classProbabilities;
    }

    @Override
    public String toString() {
        return "ClassificationResult{" +
                "category='" + category + '\'' +
                ", confidence=" + String.format("%.4f", confidence) +
                '}';
    }
}
