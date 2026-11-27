package com.conciergerie.operations.domain;

import com.conciergerie.shared.exception.InvalidTransitionException;

import java.time.OffsetDateTime;
import java.util.UUID;

public class Incident {
    private final UUID incidentId;
    private final UUID operationalCaseId;
    private final UUID propertyId;
    private final String category;
    private final IncidentSeverity severity;
    private final boolean blocking;
    private IncidentStatus status;
    private UUID assignedStaffMemberId;
    private final OffsetDateTime openedAt;

    public Incident(
            UUID incidentId,
            UUID operationalCaseId,
            UUID propertyId,
            String category,
            IncidentSeverity severity,
            boolean blocking,
            OffsetDateTime openedAt
    ) {
        this.incidentId = incidentId;
        this.operationalCaseId = operationalCaseId;
        this.propertyId = propertyId;
        this.category = category;
        this.severity = severity;
        this.blocking = blocking;
        this.status = IncidentStatus.OPEN;
        this.openedAt = openedAt;
    }

    public UUID getIncidentId() {
        return incidentId;
    }

    public UUID getOperationalCaseId() {
        return operationalCaseId;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public String getCategory() {
        return category;
    }

    public IncidentSeverity getSeverity() {
        return severity;
    }

    public boolean isBlocking() {
        return blocking;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public UUID getAssignedStaffMemberId() {
        return assignedStaffMemberId;
    }

    public OffsetDateTime getOpenedAt() {
        return openedAt;
    }

    public boolean isOpen() {
        return status != IncidentStatus.CLOSED;
    }

    public void triage() {
        if (status != IncidentStatus.OPEN && status != IncidentStatus.REOPENED) {
            throw new InvalidTransitionException("Incident can only be triaged from OPEN or REOPENED.");
        }
        this.status = IncidentStatus.TRIAGED;
    }

    public void assign(UUID staffMemberId) {
        if (status != IncidentStatus.TRIAGED) {
            throw new InvalidTransitionException("Incident can only be assigned from TRIAGED.");
        }
        this.assignedStaffMemberId = staffMemberId;
        this.status = IncidentStatus.ASSIGNED;
    }

    public void startProgress() {
        if (status != IncidentStatus.ASSIGNED) {
            throw new InvalidTransitionException("Incident can only progress from ASSIGNED.");
        }
        this.status = IncidentStatus.IN_PROGRESS;
    }

    public void resolve() {
        if (status != IncidentStatus.ASSIGNED && status != IncidentStatus.IN_PROGRESS) {
            throw new InvalidTransitionException("Incident can only resolve from ASSIGNED or IN_PROGRESS.");
        }
        this.status = IncidentStatus.RESOLVED;
    }

    public void verify() {
        if (status != IncidentStatus.RESOLVED) {
            throw new InvalidTransitionException("Incident can only be verified from RESOLVED.");
        }
        this.status = IncidentStatus.VERIFIED;
    }

    public void close() {
        if (status != IncidentStatus.VERIFIED) {
            throw new InvalidTransitionException("Incident can only be closed from VERIFIED.");
        }
        this.status = IncidentStatus.CLOSED;
    }

    public void reopen() {
        if (status != IncidentStatus.RESOLVED && status != IncidentStatus.VERIFIED && status != IncidentStatus.CLOSED) {
            throw new InvalidTransitionException("Incident can only be reopened from RESOLVED, VERIFIED or CLOSED.");
        }
        this.status = IncidentStatus.REOPENED;
    }
}
