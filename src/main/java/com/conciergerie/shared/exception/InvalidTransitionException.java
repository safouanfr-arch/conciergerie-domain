package com.conciergerie.shared.exception;

public class InvalidTransitionException extends ValidationException {
    public InvalidTransitionException(String message) {
        super("INVALID_TRANSITION", message);
    }
}
