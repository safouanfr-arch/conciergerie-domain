package com.conciergerie.operations.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EvidenceItem(
        UUID evidenceItemId,
        String subjectType,
        UUID subjectId,
        EvidenceType evidenceType,
        String storageReference,
        OffsetDateTime capturedAt,
        UUID capturedBy
) {
}
