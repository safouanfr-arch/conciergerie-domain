package com.conciergerie.operations.domain;

import com.conciergerie.shared.exception.InvalidTransitionException;

import java.time.OffsetDateTime;
import java.util.UUID;

public class CleaningTask {
    private final UUID cleaningTaskId;
    private final UUID operationalCaseId;
    private final UUID propertyId;
    private final String taskKind;
    private final OffsetDateTime plannedStartAt;
    private final OffsetDateTime plannedEndAt;
    private UUID assignedStaffMemberId;
    private CleaningTaskStatus status;

    public CleaningTask(
            UUID cleaningTaskId,
            UUID operationalCaseId,
            UUID propertyId,
            String taskKind,
            OffsetDateTime plannedStartAt,
            OffsetDateTime plannedEndAt
    ) {
        this.cleaningTaskId = cleaningTaskId;
        this.operationalCaseId = operationalCaseId;
        this.propertyId = propertyId;
        this.taskKind = taskKind;
        this.plannedStartAt = plannedStartAt;
        this.plannedEndAt = plannedEndAt;
        this.status = CleaningTaskStatus.PLANNED;
    }

    public UUID getCleaningTaskId() {
        return cleaningTaskId;
    }

    public UUID getOperationalCaseId() {
        return operationalCaseId;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public String getTaskKind() {
        return taskKind;
    }

    public OffsetDateTime getPlannedStartAt() {
        return plannedStartAt;
    }

    public OffsetDateTime getPlannedEndAt() {
        return plannedEndAt;
    }

    public UUID getAssignedStaffMemberId() {
        return assignedStaffMemberId;
    }

    public CleaningTaskStatus getStatus() {
        return status;
    }

    public void assign(UUID staffMemberId) {
        if (status != CleaningTaskStatus.PLANNED && status != CleaningTaskStatus.REWORK_REQUIRED) {
            throw new InvalidTransitionException("Cleaning task can only be assigned from PLANNED or REWORK_REQUIRED.");
        }
        this.assignedStaffMemberId = staffMemberId;
        this.status = CleaningTaskStatus.ASSIGNED;
    }

    public void accept() {
        if (status != CleaningTaskStatus.ASSIGNED) {
            throw new InvalidTransitionException("Cleaning task can only be accepted from ASSIGNED.");
        }
        this.status = CleaningTaskStatus.ACCEPTED;
    }

    public void start() {
        if (status != CleaningTaskStatus.ACCEPTED) {
            throw new InvalidTransitionException("Cleaning task can only start from ACCEPTED.");
        }
        this.status = CleaningTaskStatus.IN_PROGRESS;
    }

    public void submitForReview() {
        if (status != CleaningTaskStatus.IN_PROGRESS) {
            throw new InvalidTransitionException("Cleaning task can only be submitted from IN_PROGRESS.");
        }
        this.status = CleaningTaskStatus.SUBMITTED_FOR_REVIEW;
    }

    public void markCompleted() {
        if (status != CleaningTaskStatus.SUBMITTED_FOR_REVIEW) {
            throw new InvalidTransitionException("Cleaning task can only be completed from SUBMITTED_FOR_REVIEW.");
        }
        this.status = CleaningTaskStatus.COMPLETED;
    }

    public void markReworkRequired() {
        if (status != CleaningTaskStatus.SUBMITTED_FOR_REVIEW && status != CleaningTaskStatus.COMPLETED) {
            throw new InvalidTransitionException("Rework can only be required from SUBMITTED_FOR_REVIEW or COMPLETED.");
        }
        this.status = CleaningTaskStatus.REWORK_REQUIRED;
    }

    public void refuse() {
        if (status != CleaningTaskStatus.ASSIGNED) {
            throw new InvalidTransitionException("Cleaning task can only be refused from ASSIGNED.");
        }
        this.status = CleaningTaskStatus.REFUSED;
    }

    public void cancel() {
        if (status == CleaningTaskStatus.COMPLETED) {
            throw new InvalidTransitionException("Completed cleaning task cannot be cancelled.");
        }
        this.status = CleaningTaskStatus.CANCELLED;
    }
}
