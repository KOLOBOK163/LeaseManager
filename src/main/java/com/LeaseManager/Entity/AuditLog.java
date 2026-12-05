package com.LeaseManager.Entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "audit_logs")
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class AuditLog {

    @Id
    private String id;

    private String username;

    private AuditAction action;

    private String entityType;

    private String entityId;

    private String description;

    private String oldValue;

    private String newValue;

    private String ipAddress;

    private Instant timestamp = Instant.now();

    public enum AuditAction {
        CREATE,
        UPDATE,
        DELETE,
        LOGIN,
        LOGOUT,
        STATUS_CHANGE,
        APPROVE,
        REJECT,
        EXPORT,
        VIEW
    }
}
