package com.conciergerie.staff.repository;

import com.conciergerie.staff.domain.StaffMember;

import java.util.Optional;
import java.util.UUID;

public interface StaffMemberRepository {
    Optional<StaffMember> findById(UUID staffMemberId);

    StaffMember save(StaffMember staffMember);
}
