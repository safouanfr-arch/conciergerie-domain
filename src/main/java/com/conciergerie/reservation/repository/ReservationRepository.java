package com.conciergerie.reservation.repository;

import com.conciergerie.reservation.domain.Reservation;

import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository {
    Optional<Reservation> findById(UUID reservationId);

    Optional<Reservation> findByExternalReference(String externalReference);

    Reservation save(Reservation reservation);
}
