package com.musanid.helpdesk.config;

import com.musanid.helpdesk.ai.NaiveBayesClassifier;
import com.musanid.helpdesk.ai.PriorityEstimator;
import com.musanid.helpdesk.ai.SolutionSuggester;
import com.musanid.helpdesk.ai.TextClassifier;
import com.musanid.helpdesk.ai.TrainingData;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Creates the AI components once at start-up (the classifier is trained here). */
@Configuration
public class AiConfig {

    @Bean
    public TextClassifier textClassifier() {
        return new NaiveBayesClassifier(TrainingData.examples());
    }

    @Bean
    public PriorityEstimator priorityEstimator() {
        return new PriorityEstimator();
    }

    @Bean
    public SolutionSuggester solutionSuggester() {
        return new SolutionSuggester();
    }
}
