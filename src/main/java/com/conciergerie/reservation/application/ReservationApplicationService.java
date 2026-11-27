package com.conciergerie.reservation.application;

import com.conciergerie.reservation.aggregate.ReservationAggregate;
import com.conciergerie.reservation.application.command.ReservationCommands;
import com.conciergerie.reservation.domain.Reservation;
import com.conciergerie.reservation.domain.ReservationRevision;
import com.conciergerie.reservation.event.ReservationEvents;
import com.conciergerie.reservation.repository.ReservationRepository;
import com.conciergerie.reservation.repository.ReservationRevisionRepository;
import com.conciergerie.shared.domain.DomainEventPublisher;
import com.conciergerie.shared.exception.ConflictException;
import com.conciergerie.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ReservationApplicationService {
    private final ReservationRepository reservationRepository;
    private final ReservationRevisionRepository reservationRevisionRepository;
    private final DomainEventPublisher eventPublisher;

    public ReservationApplicationService(
            ReservationRepository reservationRepository,
            ReservationRevisionRepository reservationRevisionRepository,
            DomainEventPublisher eventPublisher
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationRevisionRepository = reservationRevisionRepository;
        this.eventPublisher = eventPublisher;
    }

    public Reservation importReservation(ReservationCommands.ImportReservation command) {
        reservationRepository.findByExternalReference(command.externalReference()).ifPresent(existing -> {
            throw new ConflictException("A reservation with this external reference already exists.");
        });

        ReservationAggregate aggregate = ReservationAggregate.importReservation(command);
        Reservation saved = reservationRepository.save(aggregate.getReservation());

        eventPublisher.publish(new ReservationEvents.ReservationImported(
                saved.getReservationId(),
                saved.getPropertyId(),
                saved.getExternalReference(),
                Instant.now()
        ));

        return saved;
    }

    public Reservation applyReservationRevision(ReservationCommands.ApplyReservationRevision command) {
        Reservation reservation = reservationRepository.findById(command.reservationId())
                .orElseThrow(() -> new NotFoundException("Reservation not found."));

        ReservationAggregate aggregate = ReservationAggregate.from(reservation);
        ReservationRevision revision = aggregate.applyRevision(command);
        reservationRevisionRepository.save(revision);

        Reservation saved = reservationRepository.save(aggregate.getReservation());
        eventPublisher.publish(new ReservationEvents.ReservationRevisionApplied(
                saved.getReservationId(),
                saved.getRevisionNumber(),
                Instant.now()
        ));
        return saved;
    }

    public Reservation cancelReservation(ReservationCommands.CancelReservation command) {
        Reservation reservation = reservationRepository.findById(command.reservationId())
                .orElseThrow(() -> new NotFoundException("Reservation not found."));

        ReservationAggregate aggregate = ReservationAggregate.from(reservation);
        aggregate.cancel();
        Reservation saved = reservationRepository.save(aggregate.getReservation());

        eventPublisher.publish(new ReservationEvents.ReservationCancelled(
                saved.getReservationId(),
                command.reason(),
                Instant.now()
        ));
        return saved;
    }

    public Reservation markReservationFulfilled(ReservationCommands.MarkReservationFulfilled command) {
        Reservation reservation = reservationRepository.findById(command.reservationId())
                .orElseThrow(() -> new NotFoundException("Reservation not found."));

        ReservationAggregate aggregate = ReservationAggregate.from(reservation);
        aggregate.fulfill();
        Reservation saved = reservationRepository.save(aggregate.getReservation());

        eventPublisher.publish(new ReservationEvents.ReservationFulfilled(
                saved.getReservationId(),
                Instant.now()
        ));
        return saved;
    }
}
