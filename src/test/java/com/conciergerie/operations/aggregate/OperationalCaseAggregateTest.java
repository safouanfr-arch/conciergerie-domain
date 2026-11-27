package com.conciergerie.operations.aggregate;

import com.conciergerie.operations.domain.CleaningTask;
import com.conciergerie.operations.domain.CleaningTaskStatus;
import com.conciergerie.operations.domain.IncidentSeverity;
import com.conciergerie.operations.domain.OperationalCase;
import com.conciergerie.operations.domain.QualityInspection;
import com.conciergerie.operations.domain.QualityInspectionStatus;
import com.conciergerie.operations.domain.Stay;
import com.conciergerie.shared.exception.AccessPlanNotActivatedException;
import com.conciergerie.shared.exception.BlockingIncidentExistsException;
import com.conciergerie.shared.exception.NoShowCutoffNotReachedException;
import com.conciergerie.shared.exception.OpenIncidentsExistException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OperationalCaseAggregateTest {

    @Test
    void inspectionFailedShouldMoveCleaningTaskToReworkRequired() {
        OperationalCaseAggregate aggregate = newAggregate(OffsetDateTime.now().minusHours(3));
        UUID cleaningTaskId = UUID.randomUUID();

        aggregate.scheduleCleaningTask(cleaningTaskId, "ARRIVAL", OffsetDateTime.now(), OffsetDateTime.now().plusHours(2));
        aggregate.assignCleaningTask(cleaningTaskId, UUID.randomUUID());
        aggregate.acceptCleaningTask(cleaningTaskId);
        aggregate.startCleaningTask(cleaningTaskId);
        aggregate.submitCleaningTaskForReview(cleaningTaskId);

        UUID inspectionId = UUID.randomUUID();
        aggregate.recordQualityInspection(inspectionId, cleaningTaskId, false);

        CleaningTask task = aggregate.getCleaningTasks().stream()
                .filter(item -> item.getCleaningTaskId().equals(cleaningTaskId))
                .findFirst()
                .orElseThrow();
        QualityInspection inspection = aggregate.getQualityInspections().stream()
                .filter(item -> item.getQualityInspectionId().equals(inspectionId))
                .findFirst()
                .orElseThrow();

        assertEquals(CleaningTaskStatus.REWORK_REQUIRED, task.getStatus());
        assertEquals(QualityInspectionStatus.FAILED, inspection.getStatus());
    }

    @Test
    void markReadyForArrivalShouldBeRejectedWhenBlockingIncidentIsOpen() {
        OperationalCaseAggregate aggregate = newAggregate(OffsetDateTime.now().minusHours(3));
        UUID cleaningTaskId = prepareAndPassInspection(aggregate);
        aggregate.openIncident(UUID.randomUUID(), "WATER_LEAK", IncidentSeverity.CRITICAL, true, OffsetDateTime.now());

        assertThrows(BlockingIncidentExistsException.class, aggregate::markPropertyReadyForArrival);

        CleaningTask task = aggregate.getCleaningTasks().stream()
                .filter(item -> item.getCleaningTaskId().equals(cleaningTaskId))
                .findFirst()
                .orElseThrow();
        assertEquals(CleaningTaskStatus.COMPLETED, task.getStatus());
    }

    @Test
    void checkInShouldBeRejectedWhenAccessPlanIsNotActivated() {
        OperationalCaseAggregate aggregate = newAggregate(OffsetDateTime.now().minusHours(3));
        prepareAndPassInspection(aggregate);
        aggregate.markPropertyReadyForArrival();

        UUID accessPlanId = UUID.randomUUID();
        aggregate.createAccessPlan(accessPlanId, OffsetDateTime.now().minusHours(1), OffsetDateTime.now().plusDays(1), "CODE");
        aggregate.setAccessPlanReady(accessPlanId);
        aggregate.shareAccessPlan(accessPlanId);

        assertThrows(AccessPlanNotActivatedException.class, () -> aggregate.recordGuestCheckIn(OffsetDateTime.now()));
    }

    @Test
    void noShowShouldBeAllowedOnlyAfterCutoff() {
        OperationalCaseAggregate aggregate = newAggregate(OffsetDateTime.now().plusHours(2));

        assertThrows(NoShowCutoffNotReachedException.class, () -> aggregate.recordNoShow(OffsetDateTime.now()));
    }

    @Test
    void closeOperationalCaseShouldBeRejectedWhenAnIncidentIsOpen() {
        OperationalCaseAggregate aggregate = newAggregate(OffsetDateTime.now().minusHours(4));
        prepareAndPassInspection(aggregate);
        aggregate.markPropertyReadyForArrival();

        UUID accessPlanId = UUID.randomUUID();
        aggregate.createAccessPlan(accessPlanId, OffsetDateTime.now().minusHours(2), OffsetDateTime.now().plusDays(1), "SMART_LOCK");
        aggregate.setAccessPlanReady(accessPlanId);
        aggregate.shareAccessPlan(accessPlanId);
        aggregate.activateAccessPlan(accessPlanId);

        aggregate.recordGuestCheckIn(OffsetDateTime.now().minusHours(1));
        aggregate.recordGuestCheckOut(OffsetDateTime.now());
        aggregate.openIncident(UUID.randomUUID(), "DAMAGE", IncidentSeverity.HIGH, false, OffsetDateTime.now());

        assertThrows(OpenIncidentsExistException.class, () -> aggregate.closeOperationalCase(Instant.now()));
    }

    private static OperationalCaseAggregate newAggregate(OffsetDateTime noShowCutoffAt) {
        UUID caseId = UUID.randomUUID();
        OperationalCase operationalCase = new OperationalCase(caseId, UUID.randomUUID(), UUID.randomUUID(), Instant.now());
        Stay stay = new Stay(UUID.randomUUID(), caseId, OffsetDateTime.now().minusDays(1), OffsetDateTime.now().plusDays(1));

        return new OperationalCaseAggregate(
                operationalCase,
                stay,
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                noShowCutoffAt
        );
    }

    private static UUID prepareAndPassInspection(OperationalCaseAggregate aggregate) {
        UUID cleaningTaskId = UUID.randomUUID();
        aggregate.scheduleCleaningTask(cleaningTaskId, "ARRIVAL", OffsetDateTime.now(), OffsetDateTime.now().plusHours(2));
        aggregate.assignCleaningTask(cleaningTaskId, UUID.randomUUID());
        aggregate.acceptCleaningTask(cleaningTaskId);
        aggregate.startCleaningTask(cleaningTaskId);
        aggregate.submitCleaningTaskForReview(cleaningTaskId);
        aggregate.recordQualityInspection(UUID.randomUUID(), cleaningTaskId, true);
        return cleaningTaskId;
    }
}
