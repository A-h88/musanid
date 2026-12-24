package com.musanid.helpdesk.exception;

/** Thrown when someone registers with an email that already has an account. */
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("An account with email " + email + " already exists");
    }
}
