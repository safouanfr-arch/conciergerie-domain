package com.conciergerie.operations.aggregate;

import com.conciergerie.operations.domain.AccessPlan;
import com.conciergerie.operations.domain.AccessPlanStatus;
import com.conciergerie.operations.domain.CleaningTask;
import com.conciergerie.operations.domain.CleaningTaskStatus;
import com.conciergerie.operations.domain.Incident;
import com.conciergerie.operations.domain.IncidentSeverity;
import com.conciergerie.operations.domain.IncidentStatus;
import com.conciergerie.operations.domain.OperationalCase;
import com.conciergerie.operations.domain.OperationalCaseStatus;
import com.conciergerie.operations.domain.QualityInspection;
import com.conciergerie.operations.domain.QualityInspectionStatus;
import com.conciergerie.operations.domain.Stay;
import com.conciergerie.operations.domain.StayStatus;
import com.conciergerie.shared.exception.AccessPlanNotActivatedException;
import com.conciergerie.shared.exception.BlockingIncidentExistsException;
import com.conciergerie.shared.exception.InspectionNotPassedException;
import com.conciergerie.shared.exception.InvalidTransitionException;
import com.conciergerie.shared.exception.NoShowCutoffNotReachedException;
import com.conciergerie.shared.exception.OpenIncidentsExistException;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class OperationalCaseAggregate {
    private final OperationalCase operationalCase;
    private final Stay stay;
    private final List<CleaningTask> cleaningTasks;
    private final List<QualityInspection> qualityInspections;
    private final List<Incident> incidents;
    private final List<AccessPlan> accessPlans;
    private final OffsetDateTime noShowCutoffAt;

    public OperationalCaseAggregate(
            OperationalCase operationalCase,
            Stay stay,
            List<CleaningTask> cleaningTasks,
            List<QualityInspection> qualityInspections,
            List<Incident> incidents,
            List<AccessPlan> accessPlans,
            OffsetDateTime noShowCutoffAt
    ) {
        this.operationalCase = operationalCase;
        this.stay = stay;
        this.cleaningTasks = new ArrayList<>(cleaningTasks);
        this.qualityInspections = new ArrayList<>(qualityInspections);
        this.incidents = new ArrayList<>(incidents);
        this.accessPlans = new ArrayList<>(accessPlans);
        this.noShowCutoffAt = noShowCutoffAt;
    }

    public static OperationalCaseAggregate create(
            UUID operationalCaseId,
            UUID reservationId,
            UUID propertyId,
            OffsetDateTime plannedCheckInAt,
            OffsetDateTime plannedCheckOutAt,
            OffsetDateTime noShowCutoffAt
    ) {
        OperationalCase operationalCase = new OperationalCase(operationalCaseId, reservationId, propertyId, Instant.now());
        Stay stay = new Stay(UUID.randomUUID(), operationalCaseId, plannedCheckInAt, plannedCheckOutAt);
        return new OperationalCaseAggregate(
                operationalCase,
                stay,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                noShowCutoffAt
        );
    }

    public CleaningTask scheduleCleaningTask(UUID cleaningTaskId, String taskKind, OffsetDateTime plannedStartAt, OffsetDateTime plannedEndAt) {
        if (operationalCase.getStatus() == OperationalCaseStatus.OPENED || operationalCase.getStatus() == OperationalCaseStatus.POST_CHECKOUT_RECOVERY) {
            operationalCase.moveToPreparingArrival();
        }
        CleaningTask task = new CleaningTask(
                cleaningTaskId,
                operationalCase.getOperationalCaseId(),
                operationalCase.getPropertyId(),
                taskKind,
                plannedStartAt,
                plannedEndAt
        );
        cleaningTasks.add(task);
        return task;
    }

    public CleaningTask assignCleaningTask(UUID cleaningTaskId, UUID staffMemberId) {
        CleaningTask task = findCleaningTask(cleaningTaskId);
        task.assign(staffMemberId);
        return task;
    }

    public CleaningTask acceptCleaningTask(UUID cleaningTaskId) {
        CleaningTask task = findCleaningTask(cleaningTaskId);
        task.accept();
        return task;
    }

    public CleaningTask startCleaningTask(UUID cleaningTaskId) {
        CleaningTask task = findCleaningTask(cleaningTaskId);
        task.start();
        return task;
    }

    public CleaningTask submitCleaningTaskForReview(UUID cleaningTaskId) {
        CleaningTask task = findCleaningTask(cleaningTaskId);
        task.submitForReview();
        return task;
    }

    public QualityInspection recordQualityInspection(UUID qualityInspectionId, UUID cleaningTaskId, boolean passed) {
        CleaningTask task = findCleaningTask(cleaningTaskId);
        if (task.getStatus() != CleaningTaskStatus.SUBMITTED_FOR_REVIEW) {
            throw new InvalidTransitionException("Inspection requires cleaning task in SUBMITTED_FOR_REVIEW.");
        }

        QualityInspection inspection = qualityInspections.stream()
                .filter(existing -> existing.getQualityInspectionId().equals(qualityInspectionId))
                .findFirst()
                .orElseGet(() -> {
                    QualityInspection created = new QualityInspection(
                            qualityInspectionId,
                            operationalCase.getOperationalCaseId(),
                            operationalCase.getPropertyId(),
                            cleaningTaskId
                    );
                    qualityInspections.add(created);
                    return created;
                });

        if (passed) {
            inspection.pass();
            task.markCompleted();
        } else {
            inspection.fail();
            task.markReworkRequired();
        }
        return inspection;
    }

    public CleaningTask requestCleaningRework(UUID cleaningTaskId) {
        CleaningTask task = findCleaningTask(cleaningTaskId);
        if (task.getStatus() != CleaningTaskStatus.COMPLETED) {
            throw new InvalidTransitionException("Late rework can only be requested from COMPLETED.");
        }
        task.markReworkRequired();
        return task;
    }

    public void markPropertyReadyForArrival() {
        boolean hasPassedInspection = qualityInspections.stream()
                .anyMatch(inspection -> inspection.getStatus() == QualityInspectionStatus.PASSED);
        if (!hasPassedInspection) {
            throw new InspectionNotPassedException();
        }

        boolean hasBlockingIncident = incidents.stream()
                .anyMatch(incident -> incident.isBlocking() && incident.getStatus() != IncidentStatus.CLOSED);
        if (hasBlockingIncident) {
            throw new BlockingIncidentExistsException();
        }

        operationalCase.markReadyForArrival();
    }

    public AccessPlan createAccessPlan(UUID accessPlanId, OffsetDateTime validFrom, OffsetDateTime validUntil, String accessMethod) {
        AccessPlan accessPlan = new AccessPlan(
                accessPlanId,
                operationalCase.getOperationalCaseId(),
                operationalCase.getPropertyId(),
                validFrom,
                validUntil,
                accessMethod
        );
        accessPlans.add(accessPlan);
        return accessPlan;
    }

    public AccessPlan setAccessPlanReady(UUID accessPlanId) {
        AccessPlan accessPlan = findAccessPlan(accessPlanId);
        accessPlan.ready();
        return accessPlan;
    }

    public AccessPlan shareAccessPlan(UUID accessPlanId) {
        AccessPlan accessPlan = findAccessPlan(accessPlanId);
        accessPlan.share();
        return accessPlan;
    }

    public AccessPlan activateAccessPlan(UUID accessPlanId) {
        AccessPlan accessPlan = findAccessPlan(accessPlanId);
        accessPlan.activate();
        return accessPlan;
    }

    public AccessPlan revokeAccessPlan(UUID accessPlanId) {
        AccessPlan accessPlan = findAccessPlan(accessPlanId);
        accessPlan.revoke();
        return accessPlan;
    }

    public void recordGuestCheckIn(OffsetDateTime checkInAt) {
        boolean hasActivatedPlan = accessPlans.stream().anyMatch(AccessPlan::isActivated);
        if (!hasActivatedPlan) {
            throw new AccessPlanNotActivatedException();
        }
        stay.checkIn(checkInAt);
        operationalCase.markStayActive();
    }

    public void recordNoShow(OffsetDateTime recordedAt) {
        if (recordedAt.isBefore(noShowCutoffAt)) {
            throw new NoShowCutoffNotReachedException();
        }
        stay.markNoShow(recordedAt);
        operationalCase.startPostCheckoutRecovery();
        revokeActiveAccessPlans();
    }

    public void recordGuestCheckOut(OffsetDateTime checkOutAt) {
        stay.checkOut(checkOutAt);
        operationalCase.startPostCheckoutRecovery();
        revokeActiveAccessPlans();
    }

    public Incident openIncident(UUID incidentId, String category, IncidentSeverity severity, boolean blocking, OffsetDateTime openedAt) {
        Incident incident = new Incident(
                incidentId,
                operationalCase.getOperationalCaseId(),
                operationalCase.getPropertyId(),
                category,
                severity,
                blocking,
                openedAt
        );
        incidents.add(incident);
        return incident;
    }

    public Incident triageIncident(UUID incidentId) {
        Incident incident = findIncident(incidentId);
        incident.triage();
        return incident;
    }

    public Incident assignIncident(UUID incidentId, UUID staffMemberId) {
        Incident incident = findIncident(incidentId);
        incident.assign(staffMemberId);
        return incident;
    }

    public Incident resolveIncident(UUID incidentId) {
        Incident incident = findIncident(incidentId);
        incident.resolve();
        return incident;
    }

    public Incident verifyIncident(UUID incidentId) {
        Incident incident = findIncident(incidentId);
        incident.verify();
        return incident;
    }

    public Incident reopenIncident(UUID incidentId) {
        Incident incident = findIncident(incidentId);
        incident.reopen();
        return incident;
    }

    public Incident closeIncident(UUID incidentId) {
        Incident incident = findIncident(incidentId);
        incident.close();
        return incident;
    }

    public void closeOperationalCase(Instant closedAt) {
        boolean hasOpenIncidents = incidents.stream().anyMatch(incident -> incident.getStatus() != IncidentStatus.CLOSED);
        if (hasOpenIncidents) {
            throw new OpenIncidentsExistException();
        }
        if (stay.getStatus() != StayStatus.COMPLETED && stay.getStatus() != StayStatus.NO_SHOW && stay.getStatus() != StayStatus.CANCELLED) {
            throw new InvalidTransitionException("Stay must be terminal before closing operational case.");
        }
        operationalCase.close(closedAt);
    }

    public OperationalCase getOperationalCase() {
        return operationalCase;
    }

    public Stay getStay() {
        return stay;
    }

    public List<CleaningTask> getCleaningTasks() {
        return List.copyOf(cleaningTasks);
    }

    public List<QualityInspection> getQualityInspections() {
        return List.copyOf(qualityInspections);
    }

    public List<Incident> getIncidents() {
        return List.copyOf(incidents);
    }

    public List<AccessPlan> getAccessPlans() {
        return List.copyOf(accessPlans);
    }

    public AccessPlan getLatestAccessPlan() {
        return accessPlans.stream()
                .max(Comparator.comparing(AccessPlan::getValidFrom))
                .orElse(null);
    }

    private CleaningTask findCleaningTask(UUID cleaningTaskId) {
        return cleaningTasks.stream()
                .filter(task -> task.getCleaningTaskId().equals(cleaningTaskId))
                .findFirst()
                .orElseThrow(() -> new InvalidTransitionException("Cleaning task not found in operational case."));
    }

    private AccessPlan findAccessPlan(UUID accessPlanId) {
        return accessPlans.stream()
                .filter(plan -> plan.getAccessPlanId().equals(accessPlanId))
                .findFirst()
                .orElseThrow(() -> new InvalidTransitionException("Access plan not found in operational case."));
    }

    private Incident findIncident(UUID incidentId) {
        return incidents.stream()
                .filter(incident -> incident.getIncidentId().equals(incidentId))
                .findFirst()
                .orElseThrow(() -> new InvalidTransitionException("Incident not found in operational case."));
    }

    private void revokeActiveAccessPlans() {
        for (AccessPlan accessPlan : accessPlans) {
            if (accessPlan.getStatus() == AccessPlanStatus.ACTIVATED) {
                accessPlan.revoke();
            }
        }
    }
}
