package com.conciergerie.operations.domain;

import com.conciergerie.shared.exception.InvalidTransitionException;

import java.time.OffsetDateTime;
import java.util.UUID;

public class QualityInspection {
    private final UUID qualityInspectionId;
    private final UUID operationalCaseId;
    private final UUID propertyId;
    private final UUID cleaningTaskId;
    private QualityInspectionStatus status;
    private UUID inspectorStaffMemberId;
    private OffsetDateTime performedAt;

    public QualityInspection(
            UUID qualityInspectionId,
            UUID operationalCaseId,
            UUID propertyId,
            UUID cleaningTaskId
    ) {
        this.qualityInspectionId = qualityInspectionId;
        this.operationalCaseId = operationalCaseId;
        this.propertyId = propertyId;
        this.cleaningTaskId = cleaningTaskId;
        this.status = QualityInspectionStatus.PLANNED;
    }

    public UUID getQualityInspectionId() {
        return qualityInspectionId;
    }

    public UUID getOperationalCaseId() {
        return operationalCaseId;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public UUID getCleaningTaskId() {
        return cleaningTaskId;
    }

    public QualityInspectionStatus getStatus() {
        return status;
    }

    public UUID getInspectorStaffMemberId() {
        return inspectorStaffMemberId;
    }

    public OffsetDateTime getPerformedAt() {
        return performedAt;
    }

    public void start(UUID inspectorStaffMemberId, OffsetDateTime startedAt) {
        if (status != QualityInspectionStatus.PLANNED) {
            throw new InvalidTransitionException("Inspection can only start from PLANNED.");
        }
        this.inspectorStaffMemberId = inspectorStaffMemberId;
        this.status = QualityInspectionStatus.IN_PROGRESS;
        this.performedAt = startedAt;
    }

    public void pass() {
        if (status != QualityInspectionStatus.PLANNED && status != QualityInspectionStatus.IN_PROGRESS) {
            throw new InvalidTransitionException("Inspection can only pass from PLANNED or IN_PROGRESS.");
        }
        this.status = QualityInspectionStatus.PASSED;
    }

    public void fail() {
        if (status != QualityInspectionStatus.PLANNED && status != QualityInspectionStatus.IN_PROGRESS) {
            throw new InvalidTransitionException("Inspection can only fail from PLANNED or IN_PROGRESS.");
        }
        this.status = QualityInspectionStatus.FAILED;
    }

    public void cancel() {
        if (status == QualityInspectionStatus.PASSED || status == QualityInspectionStatus.FAILED) {
            throw new InvalidTransitionException("Finished inspection cannot be cancelled.");
        }
        this.status = QualityInspectionStatus.CANCELLED;
    }
}
