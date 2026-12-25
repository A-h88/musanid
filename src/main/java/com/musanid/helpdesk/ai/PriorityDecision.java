package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Priority;

/** Priority chosen for a ticket and a short reason shown to the technician. */
public record PriorityDecision(Priority priority, String reason) {
}
