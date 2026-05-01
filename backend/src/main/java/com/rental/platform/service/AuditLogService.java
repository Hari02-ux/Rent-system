package com.rental.platform.service;

import com.rental.platform.dto.AuditDtos;
import com.rental.platform.model.AuditLog;
import com.rental.platform.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void log(String entityName, String entityId, String action, String details) {
        auditLogRepository.save(AuditLog.builder()
            .entityName(entityName)
            .entityId(entityId)
            .action(action)
            .details(details)
            .build());
    }

    public List<AuditDtos.AuditLogResponse> getEntityAudit(String entityId) {
        return auditLogRepository.findByEntityIdOrderByCreatedAtDesc(entityId).stream()
            .map(log -> new AuditDtos.AuditLogResponse(
                log.getId(),
                log.getEntityName(),
                log.getEntityId(),
                log.getAction(),
                log.getDetails(),
                log.getCreatedAt(),
                log.getCreatedBy()
            ))
            .toList();
    }
}
