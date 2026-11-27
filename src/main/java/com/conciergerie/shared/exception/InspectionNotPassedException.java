package com.conciergerie.shared.exception;

public class InspectionNotPassedException extends ValidationException {
    public InspectionNotPassedException() {
        super("INSPECTION_NOT_PASSED", "Property cannot be ready for arrival until quality inspection is passed.");
    }
}
