package com.conciergerie.availability.repository;

import com.conciergerie.availability.domain.AvailabilityEntry;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AvailabilityEntryRepository {
    AvailabilityEntry save(AvailabilityEntry entry);

    Optional<AvailabilityEntry> findById(UUID availabilityEntryId);

    List<AvailabilityEntry> findByPropertyId(UUID propertyId);
}
