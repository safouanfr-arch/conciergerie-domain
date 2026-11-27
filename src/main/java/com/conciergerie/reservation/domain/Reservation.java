package com.conciergerie.reservation.domain;

import com.conciergerie.shared.exception.InvalidTransitionException;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

public class Reservation {
    private final UUID reservationId;
    private final UUID propertyId;
    private final String sourcePlatform;
    private final String externalReference;
    private OffsetDateTime plannedCheckInAt;
    private OffsetDateTime plannedCheckOutAt;
    private ReservationStatus status;
    private int revisionNumber;
    private final Instant importedAt;

    public Reservation(
            UUID reservationId,
            UUID propertyId,
            String sourcePlatform,
            String externalReference,
            OffsetDateTime plannedCheckInAt,
            OffsetDateTime plannedCheckOutAt,
            Instant importedAt
    ) {
        this.reservationId = reservationId;
        this.propertyId = propertyId;
        this.sourcePlatform = sourcePlatform;
        this.externalReference = externalReference;
        this.plannedCheckInAt = plannedCheckInAt;
        this.plannedCheckOutAt = plannedCheckOutAt;
        this.status = ReservationStatus.CONFIRMED;
        this.revisionNumber = 1;
        this.importedAt = importedAt;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public String getSourcePlatform() {
        return sourcePlatform;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public OffsetDateTime getPlannedCheckInAt() {
        return plannedCheckInAt;
    }

    public OffsetDateTime getPlannedCheckOutAt() {
        return plannedCheckOutAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public int getRevisionNumber() {
        return revisionNumber;
    }

    public Instant getImportedAt() {
        return importedAt;
    }

    public void applyRevision(OffsetDateTime plannedCheckInAt, OffsetDateTime plannedCheckOutAt, int revisionNumber) {
        if (status != ReservationStatus.CONFIRMED) {
            throw new InvalidTransitionException("Only confirmed reservations can be revised.");
        }
        if (revisionNumber <= this.revisionNumber) {
            throw new InvalidTransitionException("Revision number must increase.");
        }
        this.plannedCheckInAt = plannedCheckInAt;
        this.plannedCheckOutAt = plannedCheckOutAt;
        this.revisionNumber = revisionNumber;
    }

    public void cancel() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new InvalidTransitionException("Only confirmed reservations can be cancelled.");
        }
        this.status = ReservationStatus.CANCELLED;
    }

    public void fulfill() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new InvalidTransitionException("Only confirmed reservations can be fulfilled.");
        }
        this.status = ReservationStatus.FULFILLED;
    }
}
