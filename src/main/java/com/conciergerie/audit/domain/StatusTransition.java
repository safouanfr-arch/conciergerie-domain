package com.conciergerie.audit.domain;

import java.time.Instant;
import java.util.UUID;

public record StatusTransition(
        UUID statusTransitionId,
        String entityType,
        UUID entityId,
        String fromStatus,
        String toStatus,
        Instant changedAt,
        UUID changedBy,
        String reasonCode
) {
}
