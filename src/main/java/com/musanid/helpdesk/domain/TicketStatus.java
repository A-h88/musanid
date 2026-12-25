package com.musanid.helpdesk.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Ticket life cycle. Each status knows which statuses may follow it,
 * so illegal moves (for example CLOSED back to IN_PROGRESS) are rejected.
 */
public enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;

    public Set<TicketStatus> allowedNext() {
        return switch (this) {
            case OPEN -> EnumSet.of(IN_PROGRESS, CLOSED);
            case IN_PROGRESS -> EnumSet.of(RESOLVED, OPEN);
            case RESOLVED -> EnumSet.of(CLOSED, IN_PROGRESS);
            case CLOSED -> EnumSet.noneOf(TicketStatus.class);
        };
    }

    public boolean canMoveTo(TicketStatus next) {
        return allowedNext().contains(next);
    }
}
