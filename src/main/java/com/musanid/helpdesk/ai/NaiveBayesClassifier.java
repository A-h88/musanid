package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Multinomial Naive Bayes text classifier written in plain Java.
 *
 * <p>Training counts how often each word appears in each category.
 * Classification adds log(P(category)) and log(P(word | category)) for every word,
 * using Laplace (+1) smoothing so unseen words do not give a zero probability.
 * The scores are turned into a confidence with the softmax function.</p>
 *
 * Owner: Mohammed Al-Homrani (AI classification).
 */
public class NaiveBayesClassifier implements TextClassifier {

    /** Below this confidence the ticket is sent to a human as OTHER. */
    public static final double MIN_CONFIDENCE = 0.35;

    private final Map<Category, Map<String, Integer>> wordCounts = new EnumMap<>(Category.class);
    private final Map<Category, Integer> totalWords = new EnumMap<>(Category.class);
    private final Map<Category, Integer> docCounts = new EnumMap<>(Category.class);
    private final Set<String> vocabulary = new HashSet<>();
    private int totalDocs;

    public NaiveBayesClassifier(List<TrainingExample> examples) {
        if (examples == null || examples.isEmpty()) {
            throw new IllegalArgumentException("Training data must not be empty");
        }
        examples.forEach(this::learn);
    }

    private void learn(TrainingExample example) {
        Category c = example.category();
        docCounts.merge(c, 1, Integer::sum);
        totalDocs++;
        Map<String, Integer> counts = wordCounts.computeIfAbsent(c, k -> new HashMap<>());
        for (String token : Tokenizer.tokenize(example.text())) {
            counts.merge(token, 1, Integer::sum);
            totalWords.merge(c, 1, Integer::sum);
            vocabulary.add(token);
        }
    }

    @Override
    public ClassificationResult classify(String text) {
        // words never seen in training carry no information, so they are ignored
        List<String> tokens = Tokenizer.tokenize(text).stream()
                .filter(vocabulary::contains)
                .toList();
        if (tokens.isEmpty()) {
            return new ClassificationResult(Category.OTHER, 0.0);
        }

        Map<Category, Double> logScores = new EnumMap<>(Category.class);
        for (Category c : docCounts.keySet()) {
            double score = Math.log((double) docCounts.get(c) / totalDocs);
            Map<String, Integer> counts = wordCounts.getOrDefault(c, Map.of());
            int total = totalWords.getOrDefault(c, 0);
            for (String token : tokens) {
                int count = counts.getOrDefault(token, 0);
                score += Math.log((count + 1.0) / (total + vocabulary.size()));
            }
            logScores.put(c, score);
        }

        // softmax to turn log scores into probabilities
        double max = logScores.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double sum = 0;
        Category best = Category.OTHER;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (Map.Entry<Category, Double> e : logScores.entrySet()) {
            sum += Math.exp(e.getValue() - max);
            if (e.getValue() > bestScore) {
                bestScore = e.getValue();
                best = e.getKey();
            }
        }
        double confidence = Math.exp(bestScore - max) / sum;
        if (confidence < MIN_CONFIDENCE) {
            return new ClassificationResult(Category.OTHER, confidence);
        }
        return new ClassificationResult(best, confidence);
    }
}
