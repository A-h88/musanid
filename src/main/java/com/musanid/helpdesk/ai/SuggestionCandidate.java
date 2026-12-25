package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;

/** A knowledge-base article that may be suggested as a self-service solution. */
public record SuggestionCandidate(Long id, String title, String content, Category category) {
}
