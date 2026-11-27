package com.conciergerie.reservation.application.command;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class ReservationCommands {
    private ReservationCommands() {
    }

    public record ImportReservation(
            UUID reservationId,
            UUID propertyId,
            String sourcePlatform,
            String externalReference,
            OffsetDateTime plannedCheckInAt,
            OffsetDateTime plannedCheckOutAt,
            Instant importedAt
    ) {
    }

    public record ApplyReservationRevision(
            UUID reservationId,
            int revisionNumber,
            OffsetDateTime plannedCheckInAt,
            OffsetDateTime plannedCheckOutAt,
            String changeType
    ) {
    }

    public record CancelReservation(
            UUID reservationId,
            String reason
    ) {
    }

    public record MarkReservationFulfilled(
            UUID reservationId
    ) {
    }
}
