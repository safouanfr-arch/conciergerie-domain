package com.conciergerie.operations.repository;

import com.conciergerie.operations.domain.EvidenceItem;

import java.util.List;
import java.util.UUID;

public interface EvidenceItemRepository {
    EvidenceItem save(EvidenceItem evidenceItem);

    List<EvidenceItem> findBySubject(String subjectType, UUID subjectId);
}
