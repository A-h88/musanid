package com.musanid.helpdesk.ai;

/**
 * Anything that can turn ticket text into a category.
 * The default implementation is {@link NaiveBayesClassifier}; an external
 * AI service could implement this interface later without changing other code.
 */
public interface TextClassifier {
    ClassificationResult classify(String text);
}
