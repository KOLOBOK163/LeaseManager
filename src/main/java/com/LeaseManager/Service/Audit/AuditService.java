package com.LeaseManager.Service.Audit;

import com.LeaseManager.Entity.AuditLog;
import com.LeaseManager.Repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String username, AuditLog.AuditAction action, String entityType, String entityId,
                    String description, String ipAddress) {

        AuditLog log = AuditLog.builder()
                .username(username)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .ipAddress(ipAddress)
                .timestamp(Instant.now())
                .build();

        auditLogRepository.save(log);
    }

    public void logWithChanges(String username, AuditLog.AuditAction action, String entityType, String entityId,
                               String description, String oldValue, String newValue, String ipAddress) {

        AuditLog log = AuditLog.builder()
                .username(username)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .oldValue(oldValue)
                .newValue(newValue)
                .ipAddress(ipAddress)
                .timestamp(Instant.now())
                .build();

        auditLogRepository.save(log);
    }

    public Page<AuditLog> getAllLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByTimestampDesc(pageable);
    }

    public List<AuditLog> getLogsByUser(String username) {
        return auditLogRepository.findByUsername(username);
    }

    public List<AuditLog> getLogsByEntity(String entityType, String entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    public List<AuditLog> getLogsByAction(AuditLog.AuditAction action) {
        return auditLogRepository.findByAction(action);
    }

    public List<AuditLog> getLogsByDateRange(Instant startDate, Instant endDate) {
        return auditLogRepository.findByDateRange(startDate, endDate);
    }

}
