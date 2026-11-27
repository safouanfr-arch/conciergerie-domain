package com.conciergerie.operations.repository;

import com.conciergerie.operations.domain.QualityInspection;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QualityInspectionRepository {
    Optional<QualityInspection> findById(UUID qualityInspectionId);

    List<QualityInspection> findByOperationalCaseId(UUID operationalCaseId);

    List<QualityInspection> findByCleaningTaskId(UUID cleaningTaskId);

    QualityInspection save(QualityInspection inspection);
}
