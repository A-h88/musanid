package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.Priority;

import java.util.List;
import java.util.Locale;

/**
 * Rule-based priority estimation. Rules are checked from most to least urgent,
 * and the first matching rule wins.
 *
 * Owner: Mohammed Al-Homrani (AI classification).
 */
public class PriorityEstimator {

    private static final List<String> CRITICAL_WORDS = List.of(
            "outage", "down for everyone", "all users", "whole department", "server down",
            "security breach", "ransomware", "توقف كامل", "جميع الموظفين", "اختراق");
    private static final List<String> HIGH_WORDS = List.of(
            "urgent", "cannot work", "can't work", "deadline", "manager", "patient",
            "عاجل", "لا أستطيع العمل", "متوقف");
    private static final List<String> LOW_WORDS = List.of(
            "request", "how to", "question", "new software", "when possible",
            "طلب", "استفسار", "كيف");

    public PriorityDecision estimate(String title, String description, int affectedUsers, Category category) {
        String text = ((title == null ? "" : title) + " " + (description == null ? "" : description))
                .toLowerCase(Locale.ROOT);

        if (affectedUsers >= 20 || containsAny(text, CRITICAL_WORDS)) {
            return new PriorityDecision(Priority.CRITICAL,
                    "Many users affected or outage keyword found");
        }
        if (affectedUsers >= 5 || containsAny(text, HIGH_WORDS)) {
            return new PriorityDecision(Priority.HIGH,
                    "Several users affected or urgent wording");
        }
        if (containsAny(text, LOW_WORDS)) {
            return new PriorityDecision(Priority.LOW, "Request or question, not a fault");
        }
        if (category == Category.ACCOUNT || category == Category.NETWORK) {
            return new PriorityDecision(Priority.MEDIUM,
                    "User is blocked from working (" + category.getLabel() + ")");
        }
        return new PriorityDecision(Priority.MEDIUM, "Default priority for a single user");
    }

    private static boolean containsAny(String text, List<String> words) {
        return words.stream().anyMatch(text::contains);
    }
}
