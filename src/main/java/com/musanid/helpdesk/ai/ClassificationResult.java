package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;

/** Category predicted by the classifier and how confident it is (0.0 to 1.0). */
public record ClassificationResult(Category category, double confidence) {
}
