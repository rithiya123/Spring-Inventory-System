package com.recovery.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recovery.client.InventoryServiceClient;
import com.recovery.dto.RecoveryRequestDTO;
import com.recovery.entity.RecoveryLog;
import com.recovery.entity.RecoveryStatus;
import com.recovery.repository.RecoveryLogRepository;
import com.recovery.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RecoveryService {

    private static final Logger logger = LoggerFactory.getLogger(RecoveryService.class);

    @Autowired
    private RecoveryLogRepository recoveryLogRepository;

    @Autowired
    private InventoryServiceClient inventoryServiceClient;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${recovery.max-retries:3}")
    private int maxRetries;

    @Transactional
    public RecoveryLog logRecoveryOperation(RecoveryRequestDTO requestDTO, String authorizationHeader) {
        String performedBy = extractUsernameFromToken(authorizationHeader);

        RecoveryLog recoveryLog = new RecoveryLog();
        recoveryLog.setEntityId("item-" + System.currentTimeMillis()); // You might want a better ID
        recoveryLog.setOperationType(requestDTO.getOperationType());
        recoveryLog.setOperationData(requestDTO.getOperationData());
        recoveryLog.setRecoveryToken(requestDTO.getRecoveryToken());
        recoveryLog.setPerformedBy(performedBy != null ? performedBy : requestDTO.getPerformedBy());
        recoveryLog.setStatus(RecoveryStatus.PENDING);
        recoveryLog.setRetryCount(0);

        return recoveryLogRepository.save(recoveryLog);
    }

    @Transactional
    public RecoveryLog recoverOperation(Long logId, String authorizationHeader) {
        RecoveryLog recoveryLog = recoveryLogRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Recovery log not found with id: " + logId));

        // Check if already completed
        if (recoveryLog.getStatus() == RecoveryStatus.COMPLETED) {
            return recoveryLog;
        }

        // Check max retries
        if (recoveryLog.getRetryCount() >= maxRetries) {
            recoveryLog.setStatus(RecoveryStatus.FAILED);
            recoveryLog.setErrorMessage("Max retries exceeded");
            return recoveryLogRepository.save(recoveryLog);
        }

        try {
            // Update status to processing
            recoveryLog.setStatus(RecoveryStatus.PROCESSING);
            recoveryLog.setLastRetryTime(LocalDateTime.now());
            recoveryLogRepository.save(recoveryLog);

            // Perform recovery based on service
            performRecovery(recoveryLog, authorizationHeader);

            // Mark as completed
            recoveryLog.setStatus(RecoveryStatus.COMPLETED);
            recoveryLog.setCompletedAt(LocalDateTime.now());
            recoveryLog.setErrorMessage(null);

        } catch (Exception e) {
            // Handle failure
            recoveryLog.setStatus(RecoveryStatus.FAILED);
            recoveryLog.setErrorMessage(e.getMessage());
            recoveryLog.setRetryCount(recoveryLog.getRetryCount() + 1);

            // Schedule retry if under max retries
            if (recoveryLog.getRetryCount() < maxRetries) {
                recoveryLog.setStatus(RecoveryStatus.RETRY_SCHEDULED);
                logger.info("Recovery scheduled for retry: {}", recoveryLog.getId());
            }
        }

        return recoveryLogRepository.save(recoveryLog);
    }

    private void performRecovery(RecoveryLog recoveryLog, String authorizationHeader) throws Exception {
        // Based on service name, call appropriate service
        switch (recoveryLog.getServiceName()) {
            case "inventory-service":
                recoverInventoryItem(recoveryLog, authorizationHeader);
                break;
            default:
                throw new RuntimeException("Unsupported service: " + recoveryLog.getServiceName());
        }
    }

    private void recoverInventoryItem(RecoveryLog recoveryLog, String authorizationHeader) {
        try {
            // Call inventory service to recover the item
            inventoryServiceClient.recoverInventoryItem(
                    recoveryLog.getRecoveryToken(),
                    authorizationHeader
            );
            logger.info("Successfully recovered inventory item with token: {}", recoveryLog.getRecoveryToken());
        } catch (Exception e) {
            logger.error("Failed to recover inventory item: {}", e.getMessage());
            throw new RuntimeException("Inventory recovery failed: " + e.getMessage());
        }
    }

    @Scheduled(fixedDelayString = "${recovery.retry-delay:30000}")
    @Transactional
    public void retryFailedRecoveries() {
        LocalDateTime retryTime = LocalDateTime.now().minusSeconds(30);

        List<RecoveryLog> failedLogs = recoveryLogRepository
                .findByStatusAndRetryCountLessThan(RecoveryStatus.FAILED, maxRetries);

        List<RecoveryLog> scheduledRetries = recoveryLogRepository
                .findByStatusAndLastRetryTimeBefore(RecoveryStatus.RETRY_SCHEDULED, retryTime);

        logger.info("Found {} failed recoveries and {} scheduled retries",
                failedLogs.size(), scheduledRetries.size());

        // Retry failed operations
        for (RecoveryLog log : failedLogs) {
            if (log.getRetryCount() < maxRetries) {
                log.setStatus(RecoveryStatus.RETRY_SCHEDULED);
                recoveryLogRepository.save(log);
            }
        }

        // Process scheduled retries
        for (RecoveryLog log : scheduledRetries) {
            try {
                // For scheduled retries, we need to create a new recovery attempt
                // In a real system, you might have a system token for automated retries
                recoverOperation(log.getId(), "Bearer system-retry-token");
            } catch (Exception e) {
                logger.error("Failed to retry recovery for log {}: {}", log.getId(), e.getMessage());
            }
        }
    }

    public List<RecoveryLog> getRecoveryLogsByEntityId(String entityId) {
        return recoveryLogRepository.findByEntityId(entityId);
    }

    public List<RecoveryLog> getPendingRecoveries() {
        return recoveryLogRepository.findByStatusIn(
                List.of(RecoveryStatus.PENDING, RecoveryStatus.RETRY_SCHEDULED)
        );
    }

    public List<RecoveryLog> getFailedRecoveries() {
        return recoveryLogRepository.findByStatus(RecoveryStatus.FAILED);
    }

    public Optional<RecoveryLog> getLatestRecoveryLog(String recoveryToken) {
        return recoveryLogRepository.findFirstByRecoveryTokenOrderByTimestampDesc(recoveryToken);
    }

    @Transactional
    public void cleanupOldLogs(int daysToKeep) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        // Implementation would delete logs older than cutoffDate
        // This is a simplified version
        logger.info("Cleanup would remove logs older than {}", cutoffDate);
    }

    private String extractUsernameFromToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            try {
                return jwtTokenProvider.getUsernameFromToken(token);
            } catch (Exception e) {
                logger.warn("Failed to extract username from token: {}", e.getMessage());
            }
        }
        return null;
    }
}