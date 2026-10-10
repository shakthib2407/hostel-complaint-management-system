package com.hostel.complaint.ml;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Multinomial Naive Bayes Classifier implemented in pure Java.
 * 
 * Specifically designed for text classification of hostel complaints into categories:
 * Electrical, Plumbing, Cleaning, Internet, Food, Room Maintenance, Security, Other.
 * 
 * Mathematical Formulation:
 * 1. Prior Probability: P(C) = N_C / N
 * 2. Likelihood with Laplace Smoothing (alpha = 1.0):
 *    P(w | C) = (count(w, C) + alpha) / (total_words(C) + alpha * |V|)
 * 3. Posterior Log Probability:
 *    log P(C | d) = log P(C) + sum(log P(w_i | C))
 * 4. Normalized Softmax Confidence:
 *    P(C | d) = exp(log P(C | d) - max_score) / sum(exp(log P(C' | d) - max_score))
 * 
 * Demonstrates:
 * - OOP Encapsulation (trained model state protected within instance)
 * - Pure algorithm implementation without external Python or opaque libraries
 */
public class MultinomialNaiveBayesClassifier {

    private final TextPreprocessor preprocessor;
    private final double alpha; // Laplace smoothing parameter (default: 1.0)

    // Trained model parameters
    private final Set<String> vocabulary = new HashSet<>();
    private final Set<String> categories = new HashSet<>();
    private final Map<String, Integer> categoryDocCounts = new HashMap<>();
    private final Map<String, Map<String, Integer>> wordCountsPerCategory = new HashMap<>();
    private final Map<String, Integer> totalWordsPerCategory = new HashMap<>();
    private int totalDocuments = 0;

    private boolean trained = false;

    // Singleton / shared application instance holder
    private static volatile MultinomialNaiveBayesClassifier instance;

    public MultinomialNaiveBayesClassifier() {
        this(new TextPreprocessor(), 1.0);
    }

    public MultinomialNaiveBayesClassifier(TextPreprocessor preprocessor, double alpha) {
        this.preprocessor = preprocessor != null ? preprocessor : new TextPreprocessor();
        this.alpha = alpha > 0 ? alpha : 1.0;
    }

    /**
     * Singleton instance accessor with thread-safe double-checked locking.
     */
    public static MultinomialNaiveBayesClassifier getInstance() {
        if (instance == null) {
            synchronized (MultinomialNaiveBayesClassifier.class) {
                if (instance == null) {
                    instance = new MultinomialNaiveBayesClassifier();
                    instance.loadDefaultDataset();
                }
            }
        }
        return instance;
    }

    /**
     * Trains the classifier on an in-memory list of category-text pairs.
     *
     * @param trainingData List of String[] where [0] is category and [1] is raw complaint text.
     */
    public synchronized void train(List<String[]> trainingData) {
        reset();

        if (trainingData == null || trainingData.isEmpty()) {
            throw new IllegalArgumentException("Training dataset cannot be null or empty");
        }

        for (String[] sample : trainingData) {
            if (sample == null || sample.length < 2) continue;
            String category = sample[0].trim();
            String text = sample[1].trim();

            if (category.isEmpty() || text.isEmpty()) continue;

            categories.add(category);
            categoryDocCounts.put(category, categoryDocCounts.getOrDefault(category, 0) + 1);
            totalDocuments++;

            Map<String, Integer> wordMap = wordCountsPerCategory.computeIfAbsent(category, k -> new HashMap<>());
            List<String> tokens = preprocessor.tokenize(text);

            for (String token : tokens) {
                vocabulary.add(token);
                wordMap.put(token, wordMap.getOrDefault(token, 0) + 1);
                totalWordsPerCategory.put(category, totalWordsPerCategory.getOrDefault(category, 0) + 1);
            }
        }

        this.trained = true;
    }

    /**
     * Loads training dataset from a CSV stream and trains the model.
     * CSV format: category,text
     */
    public synchronized void loadFromCsv(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            throw new IllegalArgumentException("InputStream cannot be null");
        }

        List<String[]> data = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (isHeader) {
                    isHeader = false;
                    // Skip header if it matches header format
                    if (line.toLowerCase().startsWith("category,") || line.toLowerCase().startsWith("category\t")) {
                        continue;
                    }
                }

                // Parse category and text (handles standard comma separation)
                int firstComma = line.indexOf(',');
                if (firstComma > 0) {
                    String cat = line.substring(0, firstComma).trim();
                    String txt = line.substring(firstComma + 1).trim();
                    // Strip optional surrounding quotes
                    if (txt.startsWith("\"") && txt.endsWith("\"") && txt.length() >= 2) {
                        txt = txt.substring(1, txt.length() - 1);
                    }
                    data.add(new String[]{cat, txt});
                }
            }
        }

        train(data);
    }

    /**
     * Loads default training data from classpath resource /ml/training-data.csv.
     */
    public void loadDefaultDataset() {
        try (InputStream is = getClass().getResourceAsStream("/ml/training-data.csv")) {
            if (is != null) {
                loadFromCsv(is);
            } else {
                System.err.println("Warning: /ml/training-data.csv not found on classpath. Loading fallback samples.");
                loadFallbackDataset();
            }
        } catch (Exception e) {
            System.err.println("Failed to load /ml/training-data.csv: " + e.getMessage());
            loadFallbackDataset();
        }
    }

    /**
     * Fallback representative dataset in case resource stream is not packaged.
     */
    public void loadFallbackDataset() {
        List<String[]> fallback = new ArrayList<>();
        fallback.add(new String[]{"Electrical", "Fan is not working in my room and making noise"});
        fallback.add(new String[]{"Electrical", "Tube light is damaged and power switch sparked"});
        fallback.add(new String[]{"Plumbing", "Water is leaking from the bathroom tap and washbasin"});
        fallback.add(new String[]{"Plumbing", "Drainage pipe is blocked and no water in taps"});
        fallback.add(new String[]{"Cleaning", "Corridor is dirty and dustbins are overflowing"});
        fallback.add(new String[]{"Cleaning", "Room has not been cleaned washroom needs sanitizing"});
        fallback.add(new String[]{"Internet", "Hostel wifi not working internet connection slow"});
        fallback.add(new String[]{"Internet", "Cannot connect to wifi network drops disconnects"});
        fallback.add(new String[]{"Food", "Hostel food quality is poor dinner served cold"});
        fallback.add(new String[]{"Food", "Dining hall rice was undercooked dal spoiled"});
        fallback.add(new String[]{"Room Maintenance", "Cupboard door broken window latch damaged"});
        fallback.add(new String[]{"Room Maintenance", "Door lock stuck study table drawer broken"});
        fallback.add(new String[]{"Security", "Hostel entrance gate lock damaged unauthorized stranger"});
        fallback.add(new String[]{"Security", "Corridor security light dead guard missing"});
        fallback.add(new String[]{"Other", "Gym equipment damaged laundry machine broken"});
        train(fallback);
    }

    /**
     * Predicts the most likely category for an input complaint description.
     *
     * @param rawText User entered complaint title and description
     * @return ClassificationResult containing predicted category, confidence, and class probabilities
     */
    public ClassificationResult predict(String rawText) {
        if (!trained || categories.isEmpty()) {
            return new ClassificationResult("Other", 0.50, Collections.emptyMap());
        }

        List<String> tokens = preprocessor.tokenize(rawText);
        if (tokens.isEmpty()) {
            // If text contains no tokens, return default with equal split
            return new ClassificationResult("Other", 0.20, Collections.emptyMap());
        }

        int vocabSize = Math.max(vocabulary.size(), 1);
        Map<String, Double> logScores = new HashMap<>();

        // Calculate log posterior for each class: log P(C) + sum(log P(w|C))
        for (String category : categories) {
            int docCount = categoryDocCounts.getOrDefault(category, 1);
            double logPrior = Math.log((double) docCount / totalDocuments);

            Map<String, Integer> wordCounts = wordCountsPerCategory.getOrDefault(category, Collections.emptyMap());
            int totalWordsInCat = totalWordsPerCategory.getOrDefault(category, 0);
            double denominator = totalWordsInCat + (alpha * vocabSize);

            double logLikelihoodSum = 0.0;
            for (String token : tokens) {
                // Only consider words that exist in the trained vocabulary
                if (vocabulary.contains(token)) {
                    int count = wordCounts.getOrDefault(token, 0);
                    double wordProb = (count + alpha) / denominator;
                    logLikelihoodSum += Math.log(wordProb);
                }
            }

            logScores.put(category, logPrior + logLikelihoodSum);
        }

        // Numerical stability: Subtract maximum log score before exponentiation (Log-Sum-Exp trick)
        double maxLogScore = Collections.max(logScores.values());
        double expSum = 0.0;
        Map<String, Double> expScores = new HashMap<>();

        for (Map.Entry<String, Double> entry : logScores.entrySet()) {
            double expVal = Math.exp(entry.getValue() - maxLogScore);
            expScores.put(entry.getKey(), expVal);
            expSum += expVal;
        }

        // Softmax normalization into posterior probabilities
        Map<String, Double> probabilities = new HashMap<>();
        String bestCategory = "Other";
        double highestProb = -1.0;

        for (Map.Entry<String, Double> entry : expScores.entrySet()) {
            double prob = entry.getValue() / expSum;
            probabilities.put(entry.getKey(), prob);

            if (prob > highestProb) {
                highestProb = prob;
                bestCategory = entry.getKey();
            }
        }

        return new ClassificationResult(bestCategory, highestProb, probabilities);
    }

    private void reset() {
        vocabulary.clear();
        categories.clear();
        categoryDocCounts.clear();
        wordCountsPerCategory.clear();
        totalWordsPerCategory.clear();
        totalDocuments = 0;
        trained = false;
    }

    public boolean isTrained() {
        return trained;
    }

    public int getVocabularySize() {
        return vocabulary.size();
    }

    public int getTotalDocuments() {
        return totalDocuments;
    }

    public Set<String> getCategories() {
        return Collections.unmodifiableSet(categories);
    }

    public Map<String, Integer> getCategoryDocCounts() {
        return Collections.unmodifiableMap(categoryDocCounts);
    }
}
