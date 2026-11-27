package com.conciergerie.reservation.aggregate;

import com.conciergerie.reservation.application.command.ReservationCommands;
import com.conciergerie.reservation.domain.Reservation;
import com.conciergerie.reservation.domain.ReservationRevision;

import java.time.Instant;
import java.util.UUID;

public class ReservationAggregate {
    private final Reservation reservation;

    private ReservationAggregate(Reservation reservation) {
        this.reservation = reservation;
    }

    public static ReservationAggregate from(Reservation reservation) {
        return new ReservationAggregate(reservation);
    }

    public static ReservationAggregate importReservation(ReservationCommands.ImportReservation command) {
        Reservation reservation = new Reservation(
                command.reservationId(),
                command.propertyId(),
                command.sourcePlatform(),
                command.externalReference(),
                command.plannedCheckInAt(),
                command.plannedCheckOutAt(),
                command.importedAt()
        );
        return new ReservationAggregate(reservation);
    }

    public ReservationRevision applyRevision(ReservationCommands.ApplyReservationRevision command) {
        reservation.applyRevision(command.plannedCheckInAt(), command.plannedCheckOutAt(), command.revisionNumber());
        return new ReservationRevision(
                UUID.randomUUID(),
                reservation.getReservationId(),
                command.revisionNumber(),
                command.plannedCheckInAt(),
                command.plannedCheckOutAt(),
                Instant.now(),
                command.changeType()
        );
    }

    public void cancel() {
        reservation.cancel();
    }

    public void fulfill() {
        reservation.fulfill();
    }

    public Reservation getReservation() {
        return reservation;
    }
}
