package com.recovery.dto;

public class RecoveryRequestDTO {

    private String recoveryToken;
    private String operationType;
    private String operationData;
    private String performedBy;

    // Constructors
    public RecoveryRequestDTO() {}

    public RecoveryRequestDTO(String recoveryToken, String operationType,
                              String operationData, String performedBy) {
        this.recoveryToken = recoveryToken;
        this.operationType = operationType;
        this.operationData = operationData;
        this.performedBy = performedBy;
    }

    // Getters and Setters
    public String getRecoveryToken() { return recoveryToken; }
    public void setRecoveryToken(String recoveryToken) { this.recoveryToken = recoveryToken; }

    public String getOperationType() { return operationType; }
    public void setOperationType(String operationType) { this.operationType = operationType; }

    public String getOperationData() { return operationData; }
    public void setOperationData(String operationData) { this.operationData = operationData; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
}