package com.conciergerie.operations.repository;

import com.conciergerie.operations.domain.Incident;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentRepository {
    Optional<Incident> findById(UUID incidentId);

    List<Incident> findByOperationalCaseId(UUID operationalCaseId);

    Incident save(Incident incident);
}
