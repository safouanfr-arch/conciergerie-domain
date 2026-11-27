package com.conciergerie.operations.application.command;

import com.conciergerie.operations.domain.IncidentSeverity;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public final class OperationalCaseCommands {
    private OperationalCaseCommands() {
    }

    public record OpenOperationalCase(
            UUID operationalCaseId,
            UUID reservationId,
            UUID propertyId,
            OffsetDateTime plannedCheckInAt,
            OffsetDateTime plannedCheckOutAt,
            OffsetDateTime noShowCutoffAt
    ) {
    }

    public record ScheduleCleaningTask(
            UUID operationalCaseId,
            UUID cleaningTaskId,
            String taskKind,
            OffsetDateTime plannedStartAt,
            OffsetDateTime plannedEndAt
    ) {
    }

    public record AssignCleaningTask(
            UUID operationalCaseId,
            UUID cleaningTaskId,
            UUID staffMemberId
    ) {
    }

    public record AcceptCleaningTask(
            UUID operationalCaseId,
            UUID cleaningTaskId
    ) {
    }

    public record StartCleaningTask(
            UUID operationalCaseId,
            UUID cleaningTaskId
    ) {
    }

    public record SubmitCleaningTaskForReview(
            UUID operationalCaseId,
            UUID cleaningTaskId,
            UUID submittedByStaffMemberId,
            Map<String, Boolean> checklistItems,
            OffsetDateTime submittedAt
    ) {
    }

    public record RecordQualityInspection(
            UUID operationalCaseId,
            UUID qualityInspectionId,
            UUID cleaningTaskId,
            boolean passed
    ) {
    }

    public record RequestCleaningRework(
            UUID operationalCaseId,
            UUID cleaningTaskId,
            String reason
    ) {
    }

    public record MarkPropertyReadyForArrival(
            UUID operationalCaseId
    ) {
    }

    public record CreateAccessPlan(
            UUID operationalCaseId,
            UUID accessPlanId,
            OffsetDateTime validFrom,
            OffsetDateTime validUntil,
            String accessMethod
    ) {
    }

    public record SetAccessPlanReady(
            UUID operationalCaseId,
            UUID accessPlanId
    ) {
    }

    public record ShareAccessPlan(
            UUID operationalCaseId,
            UUID accessPlanId
    ) {
    }

    public record ActivateAccessPlan(
            UUID operationalCaseId,
            UUID accessPlanId
    ) {
    }

    public record RevokeAccessPlan(
            UUID operationalCaseId,
            UUID accessPlanId,
            String reason
    ) {
    }

    public record RecordGuestCheckIn(
            UUID operationalCaseId,
            OffsetDateTime checkInAt
    ) {
    }

    public record RecordNoShow(
            UUID operationalCaseId,
            OffsetDateTime recordedAt,
            String reason
    ) {
    }

    public record RecordGuestCheckOut(
            UUID operationalCaseId,
            OffsetDateTime checkOutAt
    ) {
    }

    public record OpenIncident(
            UUID operationalCaseId,
            UUID incidentId,
            String category,
            IncidentSeverity severity,
            boolean blocking,
            OffsetDateTime openedAt
    ) {
    }

    public record TriageIncident(
            UUID operationalCaseId,
            UUID incidentId
    ) {
    }

    public record AssignIncident(
            UUID operationalCaseId,
            UUID incidentId,
            UUID staffMemberId
    ) {
    }

    public record ResolveIncident(
            UUID operationalCaseId,
            UUID incidentId
    ) {
    }

    public record VerifyIncident(
            UUID operationalCaseId,
            UUID incidentId
    ) {
    }

    public record ReopenIncident(
            UUID operationalCaseId,
            UUID incidentId,
            String reason
    ) {
    }

    public record CloseIncident(
            UUID operationalCaseId,
            UUID incidentId
    ) {
    }

    public record CloseOperationalCase(
            UUID operationalCaseId,
            Instant closedAt
    ) {
    }

    public record CancelOperationalCase(
            UUID operationalCaseId,
            String reason
    ) {
    }
}
