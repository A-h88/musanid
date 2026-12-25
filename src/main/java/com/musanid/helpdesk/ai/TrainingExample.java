package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;

/** One labelled sentence used to train the classifier. */
public record TrainingExample(String text, Category category) {
}
