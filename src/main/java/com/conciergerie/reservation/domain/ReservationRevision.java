package com.conciergerie.reservation.domain;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReservationRevision(
        UUID reservationRevisionId,
        UUID reservationId,
        int revisionNumber,
        OffsetDateTime plannedCheckInAt,
        OffsetDateTime plannedCheckOutAt,
        Instant changedAt,
        String changeType
) {
}
