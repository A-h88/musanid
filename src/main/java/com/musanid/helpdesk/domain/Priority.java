package com.musanid.helpdesk.domain;

/** Ticket priority with the target resolution time (SLA) in hours. */
public enum Priority {
    LOW(72),
    MEDIUM(24),
    HIGH(8),
    CRITICAL(2);

    private final int slaHours;

    Priority(int slaHours) {
        this.slaHours = slaHours;
    }

    public int getSlaHours() {
        return slaHours;
    }
}
