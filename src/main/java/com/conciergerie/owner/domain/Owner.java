package com.conciergerie.owner.domain;

import java.util.UUID;

public class Owner {
    private final UUID ownerId;
    private String displayName;
    private String primaryContact;
    private boolean active;

    public Owner(UUID ownerId, String displayName, String primaryContact, boolean active) {
        this.ownerId = ownerId;
        this.displayName = displayName;
        this.primaryContact = primaryContact;
        this.active = active;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPrimaryContact() {
        return primaryContact;
    }

    public boolean isActive() {
        return active;
    }
}
