package com.musanid.helpdesk.exception;

import com.musanid.helpdesk.domain.TicketStatus;

/** Thrown when a status change breaks the ticket life cycle (HTTP 409). */
public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(TicketStatus from, TicketStatus to) {
        super("A ticket cannot move from " + from + " to " + to);
    }
}
