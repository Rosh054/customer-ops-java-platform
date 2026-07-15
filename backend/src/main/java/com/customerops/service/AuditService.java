package com.customerops.service;

import com.customerops.model.AuditLog;
import com.customerops.repository.AuditLogRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditLogRepository auditLogs;

    public AuditService(AuditLogRepository auditLogs) {
        this.auditLogs = auditLogs;
    }

    @Transactional
    public void record(String actor, String action, String entityType, Long entityId, String details) {
        auditLogs.save(AuditLog.of(actor, action, entityType, entityId, details));
    }

    @Transactional(readOnly = true)
    public List<AuditLog> recent() {
        return auditLogs.findTop50ByOrderByCreatedAtDesc();
    }
}
