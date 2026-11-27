package com.conciergerie.availability.application;

import com.conciergerie.availability.aggregate.PropertyAvailabilityAggregate;
import com.conciergerie.availability.application.command.AvailabilityCommands;
import com.conciergerie.availability.domain.AvailabilityEntry;
import com.conciergerie.availability.domain.AvailabilityState;
import com.conciergerie.availability.repository.AvailabilityEntryRepository;
import com.conciergerie.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AvailabilityApplicationService {
    private final AvailabilityEntryRepository availabilityEntryRepository;

    public AvailabilityApplicationService(AvailabilityEntryRepository availabilityEntryRepository) {
        this.availabilityEntryRepository = availabilityEntryRepository;
    }

    public AvailabilityEntry createAvailabilityEntry(AvailabilityCommands.CreateAvailabilityEntry command) {
        PropertyAvailabilityAggregate aggregate = new PropertyAvailabilityAggregate(
                command.propertyId(),
                availabilityEntryRepository.findByPropertyId(command.propertyId())
        );

        AvailabilityEntry entry = aggregate.createEntry(
                command.availabilityEntryId(),
                command.startsAt(),
                command.endsAt(),
                command.state(),
                command.blockReason(),
                command.priorityRank(),
                command.sourceType(),
                command.sourceId()
        );
        return availabilityEntryRepository.save(entry);
    }

    public AvailabilityEntry blockPropertyAvailability(AvailabilityCommands.BlockPropertyAvailability command) {
        PropertyAvailabilityAggregate aggregate = new PropertyAvailabilityAggregate(
                command.propertyId(),
                availabilityEntryRepository.findByPropertyId(command.propertyId())
        );

        AvailabilityEntry blocked = aggregate.createEntry(
                command.availabilityEntryId(),
                command.startsAt(),
                command.endsAt(),
                AvailabilityState.BLOCKED,
                command.blockReason(),
                command.priorityRank(),
                command.sourceType(),
                command.sourceId()
        );
        return availabilityEntryRepository.save(blocked);
    }

    public AvailabilityEntry unblockPropertyAvailability(AvailabilityCommands.UnblockPropertyAvailability command) {
        availabilityEntryRepository.findById(command.availabilityEntryId())
                .orElseThrow(() -> new NotFoundException("Availability entry not found."));

        PropertyAvailabilityAggregate aggregate = new PropertyAvailabilityAggregate(
                command.propertyId(),
                availabilityEntryRepository.findByPropertyId(command.propertyId())
        );

        AvailabilityEntry closed = aggregate.closeEntry(command.availabilityEntryId());
        return availabilityEntryRepository.save(closed);
    }
}
