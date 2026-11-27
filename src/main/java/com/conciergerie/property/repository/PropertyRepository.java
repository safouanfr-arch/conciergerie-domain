package com.conciergerie.property.repository;

import com.conciergerie.property.domain.Property;

import java.util.Optional;
import java.util.UUID;

public interface PropertyRepository {
    Optional<Property> findById(UUID propertyId);

    Property save(Property property);
}
