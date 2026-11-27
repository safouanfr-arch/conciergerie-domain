package com.conciergerie.availability.application.command;

import com.conciergerie.availability.domain.AvailabilityState;
import com.conciergerie.availability.domain.BlockReason;

import java.time.OffsetDateTime;
import java.util.UUID;

public final class AvailabilityCommands {
    private AvailabilityCommands() {
    }

    public record CreateAvailabilityEntry(
            UUID availabilityEntryId,
            UUID propertyId,
            OffsetDateTime startsAt,
            OffsetDateTime endsAt,
            AvailabilityState state,
            BlockReason blockReason,
            int priorityRank,
            String sourceType,
            UUID sourceId
    ) {
    }

    public record BlockPropertyAvailability(
            UUID availabilityEntryId,
            UUID propertyId,
            OffsetDateTime startsAt,
            OffsetDateTime endsAt,
            BlockReason blockReason,
            int priorityRank,
            String sourceType,
            UUID sourceId
    ) {
    }

    public record UnblockPropertyAvailability(
            UUID availabilityEntryId,
            UUID propertyId
    ) {
    }
}
