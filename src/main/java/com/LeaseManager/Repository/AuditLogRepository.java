package com.LeaseManager.Repository;

import com.LeaseManager.Entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AuditLogRepository extends MongoRepository<AuditLog, String> {

    List<AuditLog> findByUsername(String username);

    List<AuditLog> findByEntityTypeAndEntityId(String entityType, String entityId);

    List<AuditLog> findByAction(AuditLog.AuditAction action);

    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

    @Query("{ 'timestamp' : { $gte : ?0, $lte : ?1 } }")
    List<AuditLog> findByDateRange(Instant startDate, Instant endDate);

}
