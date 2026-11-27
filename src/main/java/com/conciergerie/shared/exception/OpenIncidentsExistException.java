package com.conciergerie.shared.exception;

public class OpenIncidentsExistException extends ValidationException {
    public OpenIncidentsExistException() {
        super("OPEN_INCIDENTS_EXIST", "Operational case cannot be closed while incidents are still open.");
    }
}
