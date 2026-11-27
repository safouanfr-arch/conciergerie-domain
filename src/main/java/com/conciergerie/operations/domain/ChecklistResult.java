package com.conciergerie.operations.domain;

import com.conciergerie.shared.exception.ValidationException;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public class ChecklistResult {
    private final UUID checklistResultId;
    private final ChecklistType checklistType;
    private final UUID cleaningTaskId;
    private final UUID qualityInspectionId;
    private final UUID submittedByStaffMemberId;
    private final OffsetDateTime submittedAt;
    private final Map<String, Boolean> items;
    private ChecklistResultStatus status;

    public ChecklistResult(
            UUID checklistResultId,
            ChecklistType checklistType,
            UUID cleaningTaskId,
            UUID qualityInspectionId,
            UUID submittedByStaffMemberId,
            OffsetDateTime submittedAt,
            Map<String, Boolean> items
    ) {
        if (cleaningTaskId == null && qualityInspectionId == null) {
            throw new ValidationException("CHECKLIST_SUBJECT_REQUIRED", "Checklist must target a cleaning task or quality inspection.");
        }
        if (cleaningTaskId != null && qualityInspectionId != null) {
            throw new ValidationException("CHECKLIST_SUBJECT_AMBIGUOUS", "Checklist cannot target both cleaning task and quality inspection.");
        }
        this.checklistResultId = checklistResultId;
        this.checklistType = checklistType;
        this.cleaningTaskId = cleaningTaskId;
        this.qualityInspectionId = qualityInspectionId;
        this.submittedByStaffMemberId = submittedByStaffMemberId;
        this.submittedAt = submittedAt;
        this.items = Map.copyOf(items);
        this.status = ChecklistResultStatus.SUBMITTED;
    }

    public UUID getChecklistResultId() {
        return checklistResultId;
    }

    public ChecklistType getChecklistType() {
        return checklistType;
    }

    public UUID getCleaningTaskId() {
        return cleaningTaskId;
    }

    public UUID getQualityInspectionId() {
        return qualityInspectionId;
    }

    public UUID getSubmittedByStaffMemberId() {
        return submittedByStaffMemberId;
    }

    public OffsetDateTime getSubmittedAt() {
        return submittedAt;
    }

    public Map<String, Boolean> getItems() {
        return items;
    }

    public ChecklistResultStatus getStatus() {
        return status;
    }

    public void lock() {
        this.status = ChecklistResultStatus.LOCKED;
    }
}
