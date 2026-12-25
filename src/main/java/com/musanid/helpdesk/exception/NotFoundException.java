package com.musanid.helpdesk.exception;

/** Thrown when a ticket, user or article does not exist (HTTP 404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
