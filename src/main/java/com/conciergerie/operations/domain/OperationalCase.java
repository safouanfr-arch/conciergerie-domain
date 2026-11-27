package com.conciergerie.operations.domain;

import com.conciergerie.shared.exception.InvalidTransitionException;

import java.time.Instant;
import java.util.UUID;

public class OperationalCase {
    private final UUID operationalCaseId;
    private final UUID reservationId;
    private final UUID propertyId;
    private OperationalCaseStatus status;
    private final Instant openedAt;
    private Instant closedAt;

    public OperationalCase(UUID operationalCaseId, UUID reservationId, UUID propertyId, Instant openedAt) {
        this.operationalCaseId = operationalCaseId;
        this.reservationId = reservationId;
        this.propertyId = propertyId;
        this.status = OperationalCaseStatus.OPENED;
        this.openedAt = openedAt;
    }

    public UUID getOperationalCaseId() {
        return operationalCaseId;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public OperationalCaseStatus getStatus() {
        return status;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void moveToPreparingArrival() {
        if (status != OperationalCaseStatus.OPENED && status != OperationalCaseStatus.POST_CHECKOUT_RECOVERY) {
            throw new InvalidTransitionException("Operational case cannot move to PREPARING_ARRIVAL from current status.");
        }
        this.status = OperationalCaseStatus.PREPARING_ARRIVAL;
    }

    public void markReadyForArrival() {
        if (status != OperationalCaseStatus.PREPARING_ARRIVAL) {
            throw new InvalidTransitionException("Operational case must be PREPARING_ARRIVAL before READY_FOR_ARRIVAL.");
        }
        this.status = OperationalCaseStatus.READY_FOR_ARRIVAL;
    }

    public void markStayActive() {
        if (status != OperationalCaseStatus.READY_FOR_ARRIVAL) {
            throw new InvalidTransitionException("Operational case must be READY_FOR_ARRIVAL before STAY_ACTIVE.");
        }
        this.status = OperationalCaseStatus.STAY_ACTIVE;
    }

    public void startPostCheckoutRecovery() {
        if (status != OperationalCaseStatus.STAY_ACTIVE && status != OperationalCaseStatus.READY_FOR_ARRIVAL) {
            throw new InvalidTransitionException("Post-checkout recovery can only start after stay lifecycle.");
        }
        this.status = OperationalCaseStatus.POST_CHECKOUT_RECOVERY;
    }

    public void close(Instant closedAt) {
        if (status != OperationalCaseStatus.POST_CHECKOUT_RECOVERY) {
            throw new InvalidTransitionException("Operational case can only be closed from POST_CHECKOUT_RECOVERY.");
        }
        this.status = OperationalCaseStatus.CLOSED;
        this.closedAt = closedAt;
    }

    public void cancel() {
        if (status == OperationalCaseStatus.CLOSED) {
            throw new InvalidTransitionException("Closed operational case cannot be cancelled.");
        }
        this.status = OperationalCaseStatus.CANCELLED;
    }
}
