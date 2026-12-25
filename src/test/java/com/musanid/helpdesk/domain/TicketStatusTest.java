package com.musanid.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for the ticket life cycle. Owner: Maher Al-Otaibi. */
class TicketStatusTest {

    @Test
    void openCanStartProgress() {
        assertThat(TicketStatus.OPEN.canMoveTo(TicketStatus.IN_PROGRESS)).isTrue();
    }

    @Test
    void closedIsFinal() {
        for (TicketStatus s : TicketStatus.values()) {
            assertThat(TicketStatus.CLOSED.canMoveTo(s)).isFalse();
        }
    }

    @Test
    void openCannotJumpToResolved() {
        assertThat(TicketStatus.OPEN.canMoveTo(TicketStatus.RESOLVED)).isFalse();
    }
}
