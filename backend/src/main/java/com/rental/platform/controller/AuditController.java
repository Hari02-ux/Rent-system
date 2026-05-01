package com.rental.platform.controller;

import com.rental.platform.dto.AuditDtos;
import com.rental.platform.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogService auditLogService;

    @GetMapping("/{entityId}")
    @PreAuthorize("hasAnyRole('ADMIN','OWNER')")
    public List<AuditDtos.AuditLogResponse> byEntity(@PathVariable String entityId) {
        return auditLogService.getEntityAudit(entityId);
    }
}
