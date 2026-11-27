package com.conciergerie.operations.event;

import com.conciergerie.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public final class OperationEvents {
    private OperationEvents() {
    }

    public record OperationalCaseOpened(
            UUID operationalCaseId,
            UUID reservationId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record CleaningTaskAssigned(
            UUID operationalCaseId,
            UUID cleaningTaskId,
            UUID staffMemberId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record CleaningTaskSubmittedForReview(
            UUID operationalCaseId,
            UUID cleaningTaskId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record QualityInspectionPassed(
            UUID operationalCaseId,
            UUID qualityInspectionId,
            UUID cleaningTaskId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record QualityInspectionFailed(
            UUID operationalCaseId,
            UUID qualityInspectionId,
            UUID cleaningTaskId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record PropertyReadyForArrival(
            UUID operationalCaseId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record GuestCheckedIn(
            UUID operationalCaseId,
            UUID stayId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record GuestNoShowRecorded(
            UUID operationalCaseId,
            UUID stayId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record GuestCheckedOut(
            UUID operationalCaseId,
            UUID stayId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record IncidentOpened(
            UUID operationalCaseId,
            UUID incidentId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record IncidentResolved(
            UUID operationalCaseId,
            UUID incidentId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record IncidentReopened(
            UUID operationalCaseId,
            UUID incidentId,
            Instant occurredAt
    ) implements DomainEvent {
    }

    public record OperationalCaseClosed(
            UUID operationalCaseId,
            UUID reservationId,
            Instant occurredAt
    ) implements DomainEvent {
    }
}
