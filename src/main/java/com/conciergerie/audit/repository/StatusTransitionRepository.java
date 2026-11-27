package com.conciergerie.audit.repository;

import com.conciergerie.audit.domain.StatusTransition;

import java.util.List;
import java.util.UUID;

public interface StatusTransitionRepository {
    StatusTransition save(StatusTransition transition);

    List<StatusTransition> findByEntity(String entityType, UUID entityId);
}
