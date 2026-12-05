package com.LeaseManager.Dto.Audit;

import com.LeaseManager.Entity.AuditLog;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuditLogResponse {
    private String id;
    private String username;
    private AuditLog.AuditAction action;
    private String entityType;
    private String entityId;
    private String description;
    private String oldValue;
    private String newValue;
    private String ipAddress;
    private Instant timestamp;
}
