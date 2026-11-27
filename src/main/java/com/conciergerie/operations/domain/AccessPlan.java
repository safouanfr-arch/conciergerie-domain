package com.conciergerie.operations.domain;

import com.conciergerie.shared.exception.InvalidTransitionException;

import java.time.OffsetDateTime;
import java.util.UUID;

public class AccessPlan {
    private final UUID accessPlanId;
    private final UUID operationalCaseId;
    private final UUID propertyId;
    private final OffsetDateTime validFrom;
    private final OffsetDateTime validUntil;
    private final String accessMethod;
    private AccessPlanStatus status;

    public AccessPlan(
            UUID accessPlanId,
            UUID operationalCaseId,
            UUID propertyId,
            OffsetDateTime validFrom,
            OffsetDateTime validUntil,
            String accessMethod
    ) {
        this.accessPlanId = accessPlanId;
        this.operationalCaseId = operationalCaseId;
        this.propertyId = propertyId;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.accessMethod = accessMethod;
        this.status = AccessPlanStatus.DRAFT;
    }

    public UUID getAccessPlanId() {
        return accessPlanId;
    }

    public UUID getOperationalCaseId() {
        return operationalCaseId;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public OffsetDateTime getValidFrom() {
        return validFrom;
    }

    public OffsetDateTime getValidUntil() {
        return validUntil;
    }

    public String getAccessMethod() {
        return accessMethod;
    }

    public AccessPlanStatus getStatus() {
        return status;
    }

    public boolean isActivated() {
        return status == AccessPlanStatus.ACTIVATED;
    }

    public void ready() {
        if (status != AccessPlanStatus.DRAFT) {
            throw new InvalidTransitionException("Access plan can only become READY from DRAFT.");
        }
        this.status = AccessPlanStatus.READY;
    }

    public void share() {
        if (status != AccessPlanStatus.READY) {
            throw new InvalidTransitionException("Access plan can only become SHARED from READY.");
        }
        this.status = AccessPlanStatus.SHARED;
    }

    public void activate() {
        if (status != AccessPlanStatus.SHARED) {
            throw new InvalidTransitionException("Access plan can only become ACTIVATED from SHARED.");
        }
        this.status = AccessPlanStatus.ACTIVATED;
    }

    public void revoke() {
        if (status == AccessPlanStatus.EXPIRED) {
            throw new InvalidTransitionException("Expired access plan cannot be revoked.");
        }
        this.status = AccessPlanStatus.REVOKED;
    }

    public void expire() {
        this.status = AccessPlanStatus.EXPIRED;
    }
}
