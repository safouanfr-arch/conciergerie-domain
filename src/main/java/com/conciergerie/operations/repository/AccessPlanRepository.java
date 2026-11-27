package com.conciergerie.operations.repository;

import com.conciergerie.operations.domain.AccessPlan;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccessPlanRepository {
    Optional<AccessPlan> findById(UUID accessPlanId);

    List<AccessPlan> findByOperationalCaseId(UUID operationalCaseId);

    AccessPlan save(AccessPlan accessPlan);
}
