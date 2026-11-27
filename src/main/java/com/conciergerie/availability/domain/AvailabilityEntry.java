package com.conciergerie.availability.domain;

import com.conciergerie.shared.exception.ValidationException;

import java.time.OffsetDateTime;
import java.util.UUID;

public class AvailabilityEntry {
    private final UUID availabilityEntryId;
    private final UUID propertyId;
    private final OffsetDateTime startsAt;
    private final OffsetDateTime endsAt;
    private AvailabilityState state;
    private BlockReason blockReason;
    private final int priorityRank;
    private final String sourceType;
    private final UUID sourceId;

    public AvailabilityEntry(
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
        if (!startsAt.isBefore(endsAt)) {
            throw new ValidationException("INVALID_DATE_RANGE", "Availability range is invalid.");
        }
        if (priorityRank <= 0) {
            throw new ValidationException("PRIORITY_REQUIRED", "Priority rank must be positive.");
        }
        if (state == AvailabilityState.BLOCKED && blockReason == null) {
            throw new ValidationException("BLOCK_REASON_REQUIRED_WHEN_BLOCKED", "Block reason is required for blocked state.");
        }
        this.availabilityEntryId = availabilityEntryId;
        this.propertyId = propertyId;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.state = state;
        this.blockReason = blockReason;
        this.priorityRank = priorityRank;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
    }

    public UUID getAvailabilityEntryId() {
        return availabilityEntryId;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public OffsetDateTime getStartsAt() {
        return startsAt;
    }

    public OffsetDateTime getEndsAt() {
        return endsAt;
    }

    public AvailabilityState getState() {
        return state;
    }

    public BlockReason getBlockReason() {
        return blockReason;
    }

    public int getPriorityRank() {
        return priorityRank;
    }

    public String getSourceType() {
        return sourceType;
    }

    public UUID getSourceId() {
        return sourceId;
    }

    public void close() {
        this.state = AvailabilityState.CLOSED;
        this.blockReason = BlockReason.NONE;
    }
}
