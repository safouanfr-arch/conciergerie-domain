package com.conciergerie.owner.repository;

import com.conciergerie.owner.domain.Owner;

import java.util.Optional;
import java.util.UUID;

public interface OwnerRepository {
    Optional<Owner> findById(UUID ownerId);

    Owner save(Owner owner);
}
