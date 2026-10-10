package com.hostel.complaint.ml;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Encapsulates the statistical evaluation results of the Naive Bayes model.
 * 
 * Provides:
 * - Overall Accuracy
 * - Per-Category Precision, Recall, and F1-Score
 * - Macro-Average Precision, Recall, and F1-Score
 * - Confusion Matrix
 * - Total Train and Test sample counts
 */
public class EvaluationMetrics {

    private final int totalTestSamples;
    private final int correctPredictions;
    private final double accuracy;
    private final double macroPrecision;
    private final double macroRecall;
    private final double macroF1Score;

    private final List<String> categoryList;
    private final Map<String, Double> precisionMap;
    private final Map<String, Double> recallMap;
    private final Map<String, Double> f1Map;
    private final Map<String, Integer> supportMap;
    private final int[][] confusionMatrix;

    public EvaluationMetrics(int totalTestSamples, int correctPredictions, double accuracy,
                             double macroPrecision, double macroRecall, double macroF1Score,
                             List<String> categoryList,
                             Map<String, Double> precisionMap,
                             Map<String, Double> recallMap,
                             Map<String, Double> f1Map,
                             Map<String, Integer> supportMap,
                             int[][] confusionMatrix) {
        this.totalTestSamples = totalTestSamples;
        this.correctPredictions = correctPredictions;
        this.accuracy = accuracy;
        this.macroPrecision = macroPrecision;
        this.macroRecall = macroRecall;
        this.macroF1Score = macroF1Score;
        this.categoryList = categoryList != null ? Collections.unmodifiableList(categoryList) : Collections.emptyList();
        this.precisionMap = precisionMap != null ? Collections.unmodifiableMap(precisionMap) : Collections.emptyMap();
        this.recallMap = recallMap != null ? Collections.unmodifiableMap(recallMap) : Collections.emptyMap();
        this.f1Map = f1Map != null ? Collections.unmodifiableMap(f1Map) : Collections.emptyMap();
        this.supportMap = supportMap != null ? Collections.unmodifiableMap(supportMap) : Collections.emptyMap();
        this.confusionMatrix = confusionMatrix;
    }

    public int getTotalTestSamples() {
        return totalTestSamples;
    }

    public int getCorrectPredictions() {
        return correctPredictions;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public double getMacroPrecision() {
        return macroPrecision;
    }

    public double getMacroRecall() {
        return macroRecall;
    }

    public double getMacroF1Score() {
        return macroF1Score;
    }

    public List<String> getCategoryList() {
        return categoryList;
    }

    public Map<String, Double> getPrecisionMap() {
        return precisionMap;
    }

    public Map<String, Double> getRecallMap() {
        return recallMap;
    }

    public Map<String, Double> getF1Map() {
        return f1Map;
    }

    public Map<String, Integer> getSupportMap() {
        return supportMap;
    }

    public int[][] getConfusionMatrix() {
        return confusionMatrix;
    }

    public String getFormattedSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("========================================================================================\n"));
        sb.append(String.format("       SMART HOSTEL COMPLAINT SYSTEM - NAIVE BAYES EVALUATION REPORT                    \n"));
        sb.append(String.format("========================================================================================\n"));
        sb.append(String.format("Total Test Samples: %d | Correct: %d | Accuracy: %.2f%%\n",
                totalTestSamples, correctPredictions, accuracy * 100));
        sb.append(String.format("Macro Precision: %.2f%% | Macro Recall: %.2f%% | Macro F1-Score: %.2f%%\n\n",
                macroPrecision * 100, macroRecall * 100, macroF1Score * 100));

        sb.append(String.format("%-22s %-12s %-12s %-12s %-10s\n", "Category", "Precision", "Recall", "F1-Score", "Support"));
        sb.append("----------------------------------------------------------------------------------------\n");
        for (String cat : categoryList) {
            double p = precisionMap.getOrDefault(cat, 0.0);
            double r = recallMap.getOrDefault(cat, 0.0);
            double f = f1Map.getOrDefault(cat, 0.0);
            int sup = supportMap.getOrDefault(cat, 0);
            sb.append(String.format("%-22s %-12s %-12s %-12s %-10d\n",
                    cat,
                    String.format("%.2f%%", p * 100),
                    String.format("%.2f%%", r * 100),
                    String.format("%.2f%%", f * 100),
                    sup));
        }

        sb.append("----------------------------------------------------------------------------------------\n");
        sb.append(String.format("%-22s %-12s %-12s %-12s %-10d\n\n",
                "Macro Avg",
                String.format("%.2f%%", macroPrecision * 100),
                String.format("%.2f%%", macroRecall * 100),
                String.format("%.2f%%", macroF1Score * 100),
                totalTestSamples));

        sb.append("CONFUSION MATRIX (Rows: Actual, Columns: Predicted):\n");
        sb.append(String.format("%-18s", "Actual \\ Pred"));
        for (String cat : categoryList) {
            String shortName = cat.length() > 6 ? cat.substring(0, 6) : cat;
            sb.append(String.format("%-8s", shortName));
        }
        sb.append("\n");

        for (int i = 0; i < categoryList.size(); i++) {
            String rowName = categoryList.get(i);
            String shortRow = rowName.length() > 16 ? rowName.substring(0, 16) : rowName;
            sb.append(String.format("%-18s", shortRow));
            for (int j = 0; j < categoryList.size(); j++) {
                sb.append(String.format("%-8d", confusionMatrix[i][j]));
            }
            sb.append("\n");
        }
        sb.append("========================================================================================\n");
        return sb.toString();
    }
}
