package com.recovery.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recovery_logs", indexes = {
        @Index(name = "idx_recovery_token", columnList = "recoveryToken"),
        @Index(name = "idx_entity_id", columnList = "entityId"),
        @Index(name = "idx_status_retry", columnList = "status, retryCount")
})
public class RecoveryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "service_name", nullable = false)
    private String serviceName = "inventory-service"; // Default, can be extended

    @Column(name = "entity_type", nullable = false)
    private String entityType = "InventoryItem";

    @Column(name = "entity_id", nullable = false)
    private String entityId;

    @Column(name = "operation_type", nullable = false)
    private String operationType; // CREATE, UPDATE, DELETE, RECOVER, etc.

    @Column(name = "operation_data", columnDefinition = "TEXT")
    private String operationData;

    @Column(name = "recovery_token", nullable = false)
    private String recoveryToken;

    @Column(name = "timestamp", nullable = false)
    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    @Column(name = "performed_by")
    private String performedBy;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private RecoveryStatus status = RecoveryStatus.PENDING;

    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @Column(name = "last_retry_time")
    private LocalDateTime lastRetryTime;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // Constructors
    public RecoveryLog() {}

    public RecoveryLog(String entityId, String operationType, String operationData,
                       String recoveryToken, String performedBy) {
        this.entityId = entityId;
        this.operationType = operationType;
        this.operationData = operationData;
        this.recoveryToken = recoveryToken;
        this.performedBy = performedBy;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }

    public String getOperationType() { return operationType; }
    public void setOperationType(String operationType) { this.operationType = operationType; }

    public String getOperationData() { return operationData; }
    public void setOperationData(String operationData) { this.operationData = operationData; }

    public String getRecoveryToken() { return recoveryToken; }
    public void setRecoveryToken(String recoveryToken) { this.recoveryToken = recoveryToken; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }

    public RecoveryStatus getStatus() { return status; }
    public void setStatus(RecoveryStatus status) { this.status = status; }

    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }

    public LocalDateTime getLastRetryTime() { return lastRetryTime; }
    public void setLastRetryTime(LocalDateTime lastRetryTime) { this.lastRetryTime = lastRetryTime; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}

enum RecoveryStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    RETRY_SCHEDULED
}