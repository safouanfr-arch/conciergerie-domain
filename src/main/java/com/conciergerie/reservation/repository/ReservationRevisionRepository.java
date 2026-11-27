package com.conciergerie.reservation.repository;

import com.conciergerie.reservation.domain.ReservationRevision;

import java.util.List;
import java.util.UUID;

public interface ReservationRevisionRepository {
    ReservationRevision save(ReservationRevision revision);

    List<ReservationRevision> findByReservationId(UUID reservationId);
}
