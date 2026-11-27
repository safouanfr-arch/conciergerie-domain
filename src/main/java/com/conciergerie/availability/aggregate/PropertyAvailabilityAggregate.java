package com.conciergerie.availability.aggregate;

import com.conciergerie.availability.domain.AvailabilityEntry;
import com.conciergerie.availability.domain.AvailabilityState;
import com.conciergerie.availability.domain.BlockReason;
import com.conciergerie.shared.exception.ConflictException;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PropertyAvailabilityAggregate {
    private final UUID propertyId;
    private final List<AvailabilityEntry> entries;

    public PropertyAvailabilityAggregate(UUID propertyId, List<AvailabilityEntry> entries) {
        this.propertyId = propertyId;
        this.entries = new ArrayList<>(entries);
    }

    public AvailabilityEntry createEntry(
            UUID availabilityEntryId,
            OffsetDateTime startsAt,
            OffsetDateTime endsAt,
            AvailabilityState state,
            BlockReason blockReason,
            int priorityRank,
            String sourceType,
            UUID sourceId
    ) {
        for (AvailabilityEntry existing : entries) {
            boolean overlaps = startsAt.isBefore(existing.getEndsAt()) && endsAt.isAfter(existing.getStartsAt());
            boolean conflicting = existing.getPriorityRank() == priorityRank
                    && existing.getState() != state
                    && overlaps;
            if (conflicting) {
                throw new ConflictException("Conflicting availability entry with same priority rank.");
            }
        }

        AvailabilityEntry created = new AvailabilityEntry(
                availabilityEntryId,
                propertyId,
                startsAt,
                endsAt,
                state,
                blockReason,
                priorityRank,
                sourceType,
                sourceId
        );
        entries.add(created);
        return created;
    }

    public AvailabilityEntry closeEntry(UUID availabilityEntryId) {
        AvailabilityEntry entry = entries.stream()
                .filter(existing -> existing.getAvailabilityEntryId().equals(availabilityEntryId))
                .findFirst()
                .orElseThrow(() -> new ConflictException("Availability entry not found."));
        entry.close();
        return entry;
    }
}
