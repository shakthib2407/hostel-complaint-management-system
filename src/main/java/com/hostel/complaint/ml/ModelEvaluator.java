package com.hostel.complaint.ml;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Model Evaluation Utility for Multinomial Naive Bayes.
 * 
 * Performs train/test splitting, out-of-sample evaluation, precision, recall,
 * F1-score calculation, and confusion matrix generation.
 * 
 * College Project Requirement:
 * Real measured empirical evaluation on labelled hostel complaint dataset.
 */
public class ModelEvaluator {

    /**
     * Evaluates classifier performance using train/test split.
     *
     * @param dataset Full dataset of category-text pairs
     * @param trainRatio Proportion for training (e.g., 0.80 for 80%)
     * @param seed Random seed for reproducible splitting
     * @return EvaluationMetrics containing statistical results
     */
    public static EvaluationMetrics evaluate(List<String[]> dataset, double trainRatio, long seed) {
        if (dataset == null || dataset.isEmpty()) {
            throw new IllegalArgumentException("Dataset cannot be empty for evaluation");
        }

        // Group dataset by category for stratified split
        Map<String, List<String[]>> categoryGroups = new HashMap<>();
        for (String[] row : dataset) {
            if (row != null && row.length >= 2) {
                categoryGroups.computeIfAbsent(row[0].trim(), k -> new ArrayList<>()).add(row);
            }
        }

        List<String[]> trainSet = new ArrayList<>();
        List<String[]> testSet = new ArrayList<>();
        Random random = new Random(seed);

        for (Map.Entry<String, List<String[]>> entry : categoryGroups.entrySet()) {
            List<String[]> list = new ArrayList<>(entry.getValue());
            Collections.shuffle(list, random);

            int trainSize = (int) Math.round(list.size() * trainRatio);
            if (trainSize == list.size() && list.size() > 1) {
                trainSize = list.size() - 1; // Ensure at least 1 test sample per class
            }

            for (int i = 0; i < list.size(); i++) {
                if (i < trainSize) {
                    trainSet.add(list.get(i));
                } else {
                    testSet.add(list.get(i));
                }
            }
        }

        // Train a fresh classifier on the train set only
        MultinomialNaiveBayesClassifier classifier = new MultinomialNaiveBayesClassifier();
        classifier.train(trainSet);

        // Distinct ordered categories
        List<String> categories = new ArrayList<>(categoryGroups.keySet());
        Collections.sort(categories);
        Map<String, Integer> catToIndex = new HashMap<>();
        for (int i = 0; i < categories.size(); i++) {
            catToIndex.put(categories.get(i), i);
        }

        int k = categories.size();
        int[][] confusionMatrix = new int[k][k];

        int correct = 0;
        Map<String, Integer> tp = new HashMap<>();
        Map<String, Integer> fp = new HashMap<>();
        Map<String, Integer> fn = new HashMap<>();
        Map<String, Integer> support = new HashMap<>();

        for (String cat : categories) {
            tp.put(cat, 0);
            fp.put(cat, 0);
            fn.put(cat, 0);
            support.put(cat, 0);
        }

        // Run out-of-sample predictions on testSet
        for (String[] sample : testSet) {
            String actualCat = sample[0].trim();
            String text = sample[1].trim();

            support.put(actualCat, support.getOrDefault(actualCat, 0) + 1);

            ClassificationResult result = classifier.predict(text);
            String predictedCat = result.getCategory();

            Integer actualIdx = catToIndex.get(actualCat);
            Integer predIdx = catToIndex.get(predictedCat);

            if (actualIdx != null && predIdx != null) {
                confusionMatrix[actualIdx][predIdx]++;
            }

            if (actualCat.equalsIgnoreCase(predictedCat)) {
                correct++;
                tp.put(actualCat, tp.get(actualCat) + 1);
            } else {
                fn.put(actualCat, fn.get(actualCat) + 1);
                fp.put(predictedCat, fp.getOrDefault(predictedCat, 0) + 1);
            }
        }

        double accuracy = testSet.isEmpty() ? 0.0 : (double) correct / testSet.size();

        Map<String, Double> precisionMap = new HashMap<>();
        Map<String, Double> recallMap = new HashMap<>();
        Map<String, Double> f1Map = new HashMap<>();

        double sumPrecision = 0.0;
        double sumRecall = 0.0;
        double sumF1 = 0.0;

        for (String cat : categories) {
            int truePos = tp.get(cat);
            int falsePos = fp.get(cat);
            int falseNeg = fn.get(cat);

            double p = (truePos + falsePos == 0) ? 0.0 : (double) truePos / (truePos + falsePos);
            double r = (truePos + falseNeg == 0) ? 0.0 : (double) truePos / (truePos + falseNeg);
            double f1 = (p + r == 0.0) ? 0.0 : (2.0 * p * r) / (p + r);

            precisionMap.put(cat, p);
            recallMap.put(cat, r);
            f1Map.put(cat, f1);

            sumPrecision += p;
            sumRecall += r;
            sumF1 += f1;
        }

        double macroPrecision = categories.isEmpty() ? 0.0 : sumPrecision / categories.size();
        double macroRecall = categories.isEmpty() ? 0.0 : sumRecall / categories.size();
        double macroF1 = categories.isEmpty() ? 0.0 : sumF1 / categories.size();

        return new EvaluationMetrics(
                testSet.size(), correct, accuracy,
                macroPrecision, macroRecall, macroF1,
                categories, precisionMap, recallMap, f1Map, support,
                confusionMatrix
        );
    }

    /**
     * Reads CSV from classpath or stream and runs evaluation.
     */
    public static EvaluationMetrics evaluateFromClasspath(String resourcePath, double trainRatio, long seed) throws Exception {
        List<String[]> dataset = new ArrayList<>();
        try (InputStream is = ModelEvaluator.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    if (isHeader) {
                        isHeader = false;
                        if (line.toLowerCase().startsWith("category,")) continue;
                    }
                    int comma = line.indexOf(',');
                    if (comma > 0) {
                        String cat = line.substring(0, comma).trim();
                        String txt = line.substring(comma + 1).trim();
                        dataset.add(new String[]{cat, txt});
                    }
                }
            }
        }
        return evaluate(dataset, trainRatio, seed);
    }

    /**
     * Standalone CLI runner for evaluating model performance.
     */
    public static void main(String[] args) {
        System.out.println("Starting Smart Hostel Complaint Naive Bayes Classifier Evaluation...\n");
        try {
            EvaluationMetrics metrics = evaluateFromClasspath("/ml/training-data.csv", 0.80, 42L);
            System.out.println(metrics.getFormattedSummary());
        } catch (Exception e) {
            System.err.println("Error evaluating model: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
