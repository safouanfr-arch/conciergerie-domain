package com.conciergerie.shared.exception;

public class ValidationException extends BusinessException {
    public ValidationException(String errorCode, String message) {
        super(errorCode, message);
    }
}
