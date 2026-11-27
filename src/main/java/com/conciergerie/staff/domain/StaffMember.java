package com.conciergerie.staff.domain;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class StaffMember {
    private final UUID staffMemberId;
    private String fullName;
    private StaffStatus status;
    private final Set<StaffCapability> capabilities;

    public StaffMember(UUID staffMemberId, String fullName, StaffStatus status, Set<StaffCapability> capabilities) {
        this.staffMemberId = staffMemberId;
        this.fullName = fullName;
        this.status = status;
        this.capabilities = EnumSet.copyOf(capabilities);
    }

    public UUID getStaffMemberId() {
        return staffMemberId;
    }

    public String getFullName() {
        return fullName;
    }

    public StaffStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == StaffStatus.ACTIVE;
    }

    public boolean hasCapability(StaffCapability capability) {
        return capabilities.contains(capability);
    }
}
