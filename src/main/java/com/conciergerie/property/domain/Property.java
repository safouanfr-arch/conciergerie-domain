package com.conciergerie.property.domain;

import java.util.UUID;

public class Property {
    private final UUID propertyId;
    private final UUID ownerId;
    private String internalName;
    private String timezone;
    private boolean active;

    public Property(UUID propertyId, UUID ownerId, String internalName, String timezone, boolean active) {
        this.propertyId = propertyId;
        this.ownerId = ownerId;
        this.internalName = internalName;
        this.timezone = timezone;
        this.active = active;
    }

    public UUID getPropertyId() {
        return propertyId;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getInternalName() {
        return internalName;
    }

    public String getTimezone() {
        return timezone;
    }

    public boolean isActive() {
        return active;
    }
}
