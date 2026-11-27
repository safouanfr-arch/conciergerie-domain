package com.conciergerie.operations.repository;

import com.conciergerie.operations.domain.CleaningTask;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CleaningTaskRepository {
    Optional<CleaningTask> findById(UUID cleaningTaskId);

    List<CleaningTask> findByOperationalCaseId(UUID operationalCaseId);

    CleaningTask save(CleaningTask cleaningTask);
}
