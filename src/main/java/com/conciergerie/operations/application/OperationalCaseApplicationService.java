package com.conciergerie.operations.application;

import com.conciergerie.operations.aggregate.OperationalCaseAggregate;
import com.conciergerie.operations.application.command.OperationalCaseCommands;
import com.conciergerie.operations.domain.ChecklistResult;
import com.conciergerie.operations.domain.ChecklistType;
import com.conciergerie.operations.domain.CleaningTask;
import com.conciergerie.operations.domain.Incident;
import com.conciergerie.operations.domain.OperationalCase;
import com.conciergerie.operations.domain.QualityInspection;
import com.conciergerie.operations.domain.Stay;
import com.conciergerie.operations.event.OperationEvents;
import com.conciergerie.operations.repository.AccessPlanRepository;
import com.conciergerie.operations.repository.ChecklistResultRepository;
import com.conciergerie.operations.repository.CleaningTaskRepository;
import com.conciergerie.operations.repository.IncidentRepository;
import com.conciergerie.operations.repository.OperationalCaseRepository;
import com.conciergerie.operations.repository.QualityInspectionRepository;
import com.conciergerie.operations.repository.StayRepository;
import com.conciergerie.shared.domain.DomainEventPublisher;
import com.conciergerie.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OperationalCaseApplicationService {
    private final OperationalCaseRepository operationalCaseRepository;
    private final StayRepository stayRepository;
    private final CleaningTaskRepository cleaningTaskRepository;
    private final QualityInspectionRepository qualityInspectionRepository;
    private final IncidentRepository incidentRepository;
    private final AccessPlanRepository accessPlanRepository;
    private final ChecklistResultRepository checklistResultRepository;
    private final DomainEventPublisher eventPublisher;

    public OperationalCaseApplicationService(
            OperationalCaseRepository operationalCaseRepository,
            StayRepository stayRepository,
            CleaningTaskRepository cleaningTaskRepository,
            QualityInspectionRepository qualityInspectionRepository,
            IncidentRepository incidentRepository,
            AccessPlanRepository accessPlanRepository,
            ChecklistResultRepository checklistResultRepository,
            DomainEventPublisher eventPublisher
    ) {
        this.operationalCaseRepository = operationalCaseRepository;
        this.stayRepository = stayRepository;
        this.cleaningTaskRepository = cleaningTaskRepository;
        this.qualityInspectionRepository = qualityInspectionRepository;
        this.incidentRepository = incidentRepository;
        this.accessPlanRepository = accessPlanRepository;
        this.checklistResultRepository = checklistResultRepository;
        this.eventPublisher = eventPublisher;
    }

    public OperationalCase openOperationalCase(OperationalCaseCommands.OpenOperationalCase command) {
        OperationalCaseAggregate aggregate = OperationalCaseAggregate.create(
                command.operationalCaseId(),
                command.reservationId(),
                command.propertyId(),
                command.plannedCheckInAt(),
                command.plannedCheckOutAt(),
                command.noShowCutoffAt()
        );

        OperationalCase operationalCase = operationalCaseRepository.save(aggregate.getOperationalCase());
        stayRepository.save(aggregate.getStay());

        eventPublisher.publish(new OperationEvents.OperationalCaseOpened(
                operationalCase.getOperationalCaseId(),
                operationalCase.getReservationId(),
                Instant.now()
        ));

        return operationalCase;
    }

    public CleaningTask scheduleCleaningTask(OperationalCaseCommands.ScheduleCleaningTask command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        CleaningTask task = aggregate.scheduleCleaningTask(
                command.cleaningTaskId(),
                command.taskKind(),
                command.plannedStartAt(),
                command.plannedEndAt()
        );

        operationalCaseRepository.save(aggregate.getOperationalCase());
        return cleaningTaskRepository.save(task);
    }

    public CleaningTask assignCleaningTask(OperationalCaseCommands.AssignCleaningTask command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        CleaningTask task = aggregate.assignCleaningTask(command.cleaningTaskId(), command.staffMemberId());
        CleaningTask saved = cleaningTaskRepository.save(task);

        eventPublisher.publish(new OperationEvents.CleaningTaskAssigned(
                command.operationalCaseId(),
                command.cleaningTaskId(),
                command.staffMemberId(),
                Instant.now()
        ));

        return saved;
    }

    public CleaningTask acceptCleaningTask(OperationalCaseCommands.AcceptCleaningTask command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        CleaningTask task = aggregate.acceptCleaningTask(command.cleaningTaskId());
        return cleaningTaskRepository.save(task);
    }

    public CleaningTask startCleaningTask(OperationalCaseCommands.StartCleaningTask command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        CleaningTask task = aggregate.startCleaningTask(command.cleaningTaskId());
        return cleaningTaskRepository.save(task);
    }

    public CleaningTask submitCleaningTaskForReview(OperationalCaseCommands.SubmitCleaningTaskForReview command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        CleaningTask task = aggregate.submitCleaningTaskForReview(command.cleaningTaskId());
        CleaningTask saved = cleaningTaskRepository.save(task);

        checklistResultRepository.save(new ChecklistResult(
                UUID.randomUUID(),
                ChecklistType.CLEANING,
                command.cleaningTaskId(),
                null,
                command.submittedByStaffMemberId(),
                command.submittedAt(),
                command.checklistItems()
        ));

        eventPublisher.publish(new OperationEvents.CleaningTaskSubmittedForReview(
                command.operationalCaseId(),
                command.cleaningTaskId(),
                Instant.now()
        ));

        return saved;
    }

    public QualityInspection recordQualityInspection(OperationalCaseCommands.RecordQualityInspection command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        QualityInspection inspection = aggregate.recordQualityInspection(
                command.qualityInspectionId(),
                command.cleaningTaskId(),
                command.passed()
        );

        qualityInspectionRepository.save(inspection);
        aggregate.getCleaningTasks().stream()
                .filter(task -> task.getCleaningTaskId().equals(command.cleaningTaskId()))
                .findFirst()
                .ifPresent(cleaningTaskRepository::save);

        if (command.passed()) {
            eventPublisher.publish(new OperationEvents.QualityInspectionPassed(
                    command.operationalCaseId(),
                    command.qualityInspectionId(),
                    command.cleaningTaskId(),
                    Instant.now()
            ));
        } else {
            eventPublisher.publish(new OperationEvents.QualityInspectionFailed(
                    command.operationalCaseId(),
                    command.qualityInspectionId(),
                    command.cleaningTaskId(),
                    Instant.now()
            ));
        }

        return inspection;
    }

    public CleaningTask requestCleaningRework(OperationalCaseCommands.RequestCleaningRework command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        CleaningTask task = aggregate.requestCleaningRework(command.cleaningTaskId());
        return cleaningTaskRepository.save(task);
    }

    public OperationalCase markPropertyReadyForArrival(OperationalCaseCommands.MarkPropertyReadyForArrival command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        aggregate.markPropertyReadyForArrival();
        OperationalCase saved = operationalCaseRepository.save(aggregate.getOperationalCase());

        eventPublisher.publish(new OperationEvents.PropertyReadyForArrival(
                command.operationalCaseId(),
                Instant.now()
        ));

        return saved;
    }

    public void createAccessPlan(OperationalCaseCommands.CreateAccessPlan command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        accessPlanRepository.save(aggregate.createAccessPlan(
                command.accessPlanId(),
                command.validFrom(),
                command.validUntil(),
                command.accessMethod()
        ));
    }

    public void setAccessPlanReady(OperationalCaseCommands.SetAccessPlanReady command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        accessPlanRepository.save(aggregate.setAccessPlanReady(command.accessPlanId()));
    }

    public void shareAccessPlan(OperationalCaseCommands.ShareAccessPlan command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        accessPlanRepository.save(aggregate.shareAccessPlan(command.accessPlanId()));
    }

    public void activateAccessPlan(OperationalCaseCommands.ActivateAccessPlan command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        accessPlanRepository.save(aggregate.activateAccessPlan(command.accessPlanId()));
    }

    public void revokeAccessPlan(OperationalCaseCommands.RevokeAccessPlan command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        accessPlanRepository.save(aggregate.revokeAccessPlan(command.accessPlanId()));
    }

    public void recordGuestCheckIn(OperationalCaseCommands.RecordGuestCheckIn command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        aggregate.recordGuestCheckIn(command.checkInAt());
        stayRepository.save(aggregate.getStay());
        operationalCaseRepository.save(aggregate.getOperationalCase());

        eventPublisher.publish(new OperationEvents.GuestCheckedIn(
                command.operationalCaseId(),
                aggregate.getStay().getStayId(),
                Instant.now()
        ));
    }

    public void recordNoShow(OperationalCaseCommands.RecordNoShow command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        aggregate.recordNoShow(command.recordedAt());
        stayRepository.save(aggregate.getStay());
        operationalCaseRepository.save(aggregate.getOperationalCase());
        aggregate.getAccessPlans().forEach(accessPlanRepository::save);

        eventPublisher.publish(new OperationEvents.GuestNoShowRecorded(
                command.operationalCaseId(),
                aggregate.getStay().getStayId(),
                Instant.now()
        ));
    }

    public void recordGuestCheckOut(OperationalCaseCommands.RecordGuestCheckOut command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        aggregate.recordGuestCheckOut(command.checkOutAt());
        stayRepository.save(aggregate.getStay());
        operationalCaseRepository.save(aggregate.getOperationalCase());
        aggregate.getAccessPlans().forEach(accessPlanRepository::save);

        eventPublisher.publish(new OperationEvents.GuestCheckedOut(
                command.operationalCaseId(),
                aggregate.getStay().getStayId(),
                Instant.now()
        ));
    }

    public Incident openIncident(OperationalCaseCommands.OpenIncident command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        Incident incident = aggregate.openIncident(
                command.incidentId(),
                command.category(),
                command.severity(),
                command.blocking(),
                command.openedAt()
        );
        Incident saved = incidentRepository.save(incident);

        eventPublisher.publish(new OperationEvents.IncidentOpened(
                command.operationalCaseId(),
                command.incidentId(),
                Instant.now()
        ));

        return saved;
    }

    public Incident triageIncident(OperationalCaseCommands.TriageIncident command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        Incident incident = aggregate.triageIncident(command.incidentId());
        return incidentRepository.save(incident);
    }

    public Incident assignIncident(OperationalCaseCommands.AssignIncident command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        Incident incident = aggregate.assignIncident(command.incidentId(), command.staffMemberId());
        return incidentRepository.save(incident);
    }

    public Incident resolveIncident(OperationalCaseCommands.ResolveIncident command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        Incident incident = aggregate.resolveIncident(command.incidentId());
        Incident saved = incidentRepository.save(incident);

        eventPublisher.publish(new OperationEvents.IncidentResolved(
                command.operationalCaseId(),
                command.incidentId(),
                Instant.now()
        ));

        return saved;
    }

    public Incident verifyIncident(OperationalCaseCommands.VerifyIncident command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        Incident incident = aggregate.verifyIncident(command.incidentId());
        return incidentRepository.save(incident);
    }

    public Incident reopenIncident(OperationalCaseCommands.ReopenIncident command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        Incident incident = aggregate.reopenIncident(command.incidentId());
        Incident saved = incidentRepository.save(incident);

        eventPublisher.publish(new OperationEvents.IncidentReopened(
                command.operationalCaseId(),
                command.incidentId(),
                Instant.now()
        ));

        return saved;
    }

    public Incident closeIncident(OperationalCaseCommands.CloseIncident command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        Incident incident = aggregate.closeIncident(command.incidentId());
        return incidentRepository.save(incident);
    }

    public void cancelOperationalCase(OperationalCaseCommands.CancelOperationalCase command) {
        OperationalCase operationalCase = operationalCaseRepository.findById(command.operationalCaseId())
                .orElseThrow(() -> new NotFoundException("Operational case not found."));
        operationalCase.cancel();
        operationalCaseRepository.save(operationalCase);
    }

    public OperationalCase closeOperationalCase(OperationalCaseCommands.CloseOperationalCase command) {
        OperationalCaseAggregate aggregate = loadAggregate(command.operationalCaseId());
        aggregate.closeOperationalCase(command.closedAt());
        OperationalCase saved = operationalCaseRepository.save(aggregate.getOperationalCase());

        eventPublisher.publish(new OperationEvents.OperationalCaseClosed(
                saved.getOperationalCaseId(),
                saved.getReservationId(),
                Instant.now()
        ));

        return saved;
    }

    private OperationalCaseAggregate loadAggregate(UUID operationalCaseId) {
        OperationalCase operationalCase = operationalCaseRepository.findById(operationalCaseId)
                .orElseThrow(() -> new NotFoundException("Operational case not found."));
        Stay stay = stayRepository.findByOperationalCaseId(operationalCaseId)
                .orElseThrow(() -> new NotFoundException("Stay not found for operational case."));

        List<CleaningTask> cleaningTasks = cleaningTaskRepository.findByOperationalCaseId(operationalCaseId);
        List<QualityInspection> qualityInspections = qualityInspectionRepository.findByOperationalCaseId(operationalCaseId);
        List<Incident> incidents = incidentRepository.findByOperationalCaseId(operationalCaseId);
        var accessPlans = accessPlanRepository.findByOperationalCaseId(operationalCaseId);

        OffsetDateTime noShowCutoff = stay.getPlannedCheckInAt().plusHours(6);
        return new OperationalCaseAggregate(
                operationalCase,
                stay,
                cleaningTasks,
                qualityInspections,
                incidents,
                accessPlans,
                noShowCutoff
        );
    }
}
