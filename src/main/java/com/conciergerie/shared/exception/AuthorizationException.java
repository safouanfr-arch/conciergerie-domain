package com.conciergerie.shared.exception;

public class AuthorizationException extends BusinessException {
    public AuthorizationException(String message) {
        super("UNAUTHORIZED_ACTOR", message);
    }
}
