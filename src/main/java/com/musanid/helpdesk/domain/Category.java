package com.musanid.helpdesk.domain;

/** Ticket categories predicted by the classifier. */
public enum Category {
    NETWORK("Network and internet"),
    PRINTER("Printers and scanners"),
    ACCOUNT("Accounts and passwords"),
    HARDWARE("Computers and devices"),
    SOFTWARE("Software and applications"),
    EMAIL("Email and calendar"),
    OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
