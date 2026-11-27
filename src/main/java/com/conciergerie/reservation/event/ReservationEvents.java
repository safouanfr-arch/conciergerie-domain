package com.conciergerie.reservation.event;

import com.conciergerie.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public final class ReservationEvents {
    private ReservationEvents() {
    }

    public record ReservationImported(
            UUID reservationId,
            UUID propertyId,
            String externalReference,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record ReservationRevisionApplied(
            UUID reservationId,
            int revisionNumber,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record ReservationCancelled(
            UUID reservationId,
            String reason,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record ReservationFulfilled(
            UUID reservationId,
            Instant occurredAt
    ) implements DomainEvent {
    }
}
