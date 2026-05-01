package com.rental.platform.dto;

import java.time.Instant;
import java.util.UUID;

public class AuditDtos {
    public record AuditLogResponse(
        UUID id,
        String entityName,
        String entityId,
        String action,
        String details,
        Instant createdAt,
        String createdBy
    ) {}
}
