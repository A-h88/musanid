package com.musanid.helpdesk.web.dto;

import java.util.List;

public record ClassifyResponse(String category, double confidence, String priority,
                               String priorityReason, List<String> suggestedArticles) {
}
