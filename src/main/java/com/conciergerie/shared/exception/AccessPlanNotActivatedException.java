package com.conciergerie.shared.exception;

public class AccessPlanNotActivatedException extends ValidationException {
    public AccessPlanNotActivatedException() {
        super("ACCESS_PLAN_NOT_ACTIVATED", "Guest check-in is not allowed without an activated access plan.");
    }
}
