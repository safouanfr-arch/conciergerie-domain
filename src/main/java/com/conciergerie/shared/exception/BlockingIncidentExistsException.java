package com.conciergerie.shared.exception;

public class BlockingIncidentExistsException extends ValidationException {
    public BlockingIncidentExistsException() {
        super("BLOCKING_INCIDENT_EXISTS", "Cannot continue while a blocking incident is open.");
    }
}
