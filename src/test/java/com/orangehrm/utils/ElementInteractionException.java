package com.orangehrm.utils;

/**
 * Thrown when any ElementActions interaction fails. Wraps the original
 * exception with the locator and action that failed, so a stack trace
 * points at what broke instead of just "TimeoutException" three layers deep.
 */
public class ElementInteractionException extends RuntimeException {
    public ElementInteractionException(String message, Throwable cause) {
        super(message, cause);
    }
}
