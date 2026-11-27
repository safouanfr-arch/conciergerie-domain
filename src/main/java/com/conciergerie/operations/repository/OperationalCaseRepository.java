package com.conciergerie.operations.repository;

import com.conciergerie.operations.domain.OperationalCase;

import java.util.Optional;
import java.util.UUID;

public interface OperationalCaseRepository {
    Optional<OperationalCase> findById(UUID operationalCaseId);

    Optional<OperationalCase> findByReservationId(UUID reservationId);

    OperationalCase save(OperationalCase operationalCase);
}
