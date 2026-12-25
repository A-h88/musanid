package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for knowledge-base suggestions. Owner: Mohammed Al-Homrani. */
class SolutionSuggesterTest {

    private final SolutionSuggester suggester = new SolutionSuggester();
    private final List<SuggestionCandidate> articles = List.of(
            new SuggestionCandidate(1L, "Clear a paper jam", "Open the printer tray and remove the paper",
                    Category.PRINTER),
            new SuggestionCandidate(2L, "Reset your password", "Use the self service password page",
                    Category.ACCOUNT));

    @Test
    void returnsMatchingArticleFirst() {
        var result = suggester.suggest("printer paper jam",
                new ClassificationResult(Category.PRINTER, 0.8), articles, 3);
        assertThat(result).extracting(SuggestionCandidate::id).containsExactly(1L);
    }

    @Test
    void returnsNothingWhenNoWordsMatch() {
        var result = suggester.suggest("coffee machine",
                new ClassificationResult(Category.OTHER, 0.0), articles, 3);
        assertThat(result).isEmpty();
    }
}
