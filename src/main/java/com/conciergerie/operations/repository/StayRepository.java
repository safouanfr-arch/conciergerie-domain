package com.conciergerie.operations.repository;

import com.conciergerie.operations.domain.Stay;

import java.util.Optional;
import java.util.UUID;

public interface StayRepository {
    Optional<Stay> findById(UUID stayId);

    Optional<Stay> findByOperationalCaseId(UUID operationalCaseId);

    Stay save(Stay stay);
}
