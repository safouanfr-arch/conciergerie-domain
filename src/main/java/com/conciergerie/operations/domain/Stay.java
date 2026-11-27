package com.conciergerie.operations.domain;

import com.conciergerie.shared.exception.InvalidTransitionException;

import java.time.OffsetDateTime;
import java.util.UUID;

public class Stay {
    private final UUID stayId;
    private final UUID operationalCaseId;
    private final OffsetDateTime plannedCheckInAt;
    private final OffsetDateTime plannedCheckOutAt;
    private OffsetDateTime actualCheckInAt;
    private OffsetDateTime actualCheckOutAt;
    private StayStatus status;

    public Stay(UUID stayId, UUID operationalCaseId, OffsetDateTime plannedCheckInAt, OffsetDateTime plannedCheckOutAt) {
        this.stayId = stayId;
        this.operationalCaseId = operationalCaseId;
        this.plannedCheckInAt = plannedCheckInAt;
        this.plannedCheckOutAt = plannedCheckOutAt;
        this.status = StayStatus.SCHEDULED;
    }

    public UUID getStayId() {
        return stayId;
    }

    public UUID getOperationalCaseId() {
        return operationalCaseId;
    }

    public OffsetDateTime getPlannedCheckInAt() {
        return plannedCheckInAt;
    }

    public OffsetDateTime getPlannedCheckOutAt() {
        return plannedCheckOutAt;
    }

    public OffsetDateTime getActualCheckInAt() {
        return actualCheckInAt;
    }

    public OffsetDateTime getActualCheckOutAt() {
        return actualCheckOutAt;
    }

    public StayStatus getStatus() {
        return status;
    }

    public void checkIn(OffsetDateTime checkInAt) {
        if (status != StayStatus.SCHEDULED) {
            throw new InvalidTransitionException("Stay can only check in from SCHEDULED.");
        }
        this.status = StayStatus.CHECKED_IN;
        this.actualCheckInAt = checkInAt;
    }

    public void markNoShow(OffsetDateTime noShowAt) {
        if (status != StayStatus.SCHEDULED) {
            throw new InvalidTransitionException("No-show can only be recorded from SCHEDULED.");
        }
        this.status = StayStatus.NO_SHOW;
        this.actualCheckInAt = noShowAt;
    }

    public void checkOut(OffsetDateTime checkOutAt) {
        if (status != StayStatus.CHECKED_IN && status != StayStatus.INTERRUPTED) {
            throw new InvalidTransitionException("Stay can only check out from CHECKED_IN or INTERRUPTED.");
        }
        this.status = StayStatus.COMPLETED;
        this.actualCheckOutAt = checkOutAt;
    }

    public void cancel() {
        if (status != StayStatus.SCHEDULED) {
            throw new InvalidTransitionException("Only scheduled stay can be cancelled.");
        }
        this.status = StayStatus.CANCELLED;
    }
}
