package com.conciergerie.operations.repository;

import com.conciergerie.operations.domain.ChecklistResult;

import java.util.Optional;
import java.util.UUID;

public interface ChecklistResultRepository {
    Optional<ChecklistResult> findById(UUID checklistResultId);

    ChecklistResult save(ChecklistResult checklistResult);
}
