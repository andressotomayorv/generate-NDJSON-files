package org.bbva.com.exceptions;

public class InterruptedApplicationException extends RuntimeException {
    public InterruptedApplicationException(String message) {
        super(message);
    }
}
