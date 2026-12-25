package com.musanid.helpdesk.ai;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ranks knowledge-base articles by how many words they share with the ticket.
 * Articles in the predicted category get a bonus. Articles with no shared words are dropped.
 *
 * Owner: Mohammed Al-Homrani (AI classification).
 */
public class SolutionSuggester {

    private static final double CATEGORY_BONUS = 2.0;

    public List<SuggestionCandidate> suggest(String ticketText,
                                             ClassificationResult classification,
                                             List<SuggestionCandidate> candidates,
                                             int limit) {
        Set<String> ticketWords = new HashSet<>(Tokenizer.tokenize(ticketText));
        return candidates.stream()
                .map(c -> score(ticketWords, c, classification))
                .filter(s -> s.sharedWords() > 0)
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .limit(limit)
                .map(Scored::candidate)
                .toList();
    }

    private Scored score(Set<String> ticketWords, SuggestionCandidate c, ClassificationResult cls) {
        Set<String> shared = new HashSet<>(Tokenizer.tokenize(c.title() + " " + c.content()));
        shared.retainAll(ticketWords);
        double score = shared.size();
        if (cls != null && cls.category() == c.category()) {
            score += CATEGORY_BONUS;
        }
        return new Scored(c, score, shared.size());
    }

    private record Scored(SuggestionCandidate candidate, double score, int sharedWords) {
    }
}
