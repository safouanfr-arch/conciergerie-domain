package com.conciergerie.shared.exception;

public class NoShowCutoffNotReachedException extends ValidationException {
    public NoShowCutoffNotReachedException() {
        super("NO_SHOW_CUTOFF_NOT_REACHED", "No-show cannot be recorded before cutoff time.");
    }
}
