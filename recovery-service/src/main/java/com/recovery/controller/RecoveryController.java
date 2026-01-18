package com.recovery.controller;

import com.recovery.dto.RecoveryLogDTO;
import com.recovery.dto.RecoveryRequestDTO;
import com.recovery.dto.RecoveryResponseDTO;
import com.recovery.entity.RecoveryLog;
import com.recovery.entity.RecoveryStatus;
import com.recovery.service.RecoveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/recovery")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RecoveryController {

    @Autowired
    private RecoveryService recoveryService;

    @PostMapping("/log")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RecoveryResponseDTO> logRecoveryOperation(
            @RequestBody RecoveryRequestDTO requestDTO,
            @RequestHeader("Authorization") String authorization) {

        RecoveryLog recoveryLog = recoveryService.logRecoveryOperation(requestDTO, authorization);

        RecoveryResponseDTO response = new RecoveryResponseDTO(
                true,
                "Recovery operation logged successfully",
                recoveryLog.getRecoveryToken(),
                recoveryLog.getId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/recover/{logId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RecoveryResponseDTO> recoverOperation(
            @PathVariable Long logId,
            @RequestHeader("Authorization") String authorization) {

        try {
            RecoveryLog recoveryLog = recoveryService.recoverOperation(logId, authorization);

            RecoveryResponseDTO response = new RecoveryResponseDTO(
                    recoveryLog.getStatus() == RecoveryStatus.COMPLETED,
                    recoveryLog.getStatus() == RecoveryStatus.COMPLETED ?
                            "Recovery completed successfully" : "Recovery failed: " + recoveryLog.getErrorMessage(),
                    recoveryLog.getRecoveryToken(),
                    recoveryLog.getId()
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            RecoveryResponseDTO response = new RecoveryResponseDTO(
                    false,
                    "Recovery failed: " + e.getMessage(),
                    null,
                    logId
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/logs/entity/{entityId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RecoveryLogDTO>> getRecoveryLogsByEntity(@PathVariable String entityId) {
        List<RecoveryLog> logs = recoveryService.getRecoveryLogsByEntityId(entityId);
        List<RecoveryLogDTO> dtos = logs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/logs/token/{recoveryToken}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RecoveryLogDTO>> getRecoveryLogsByToken(@PathVariable String recoveryToken) {
        List<RecoveryLog> logs = recoveryService.getRecoveryLogsByEntityId(recoveryToken);
        List<RecoveryLogDTO> dtos = logs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RecoveryLogDTO>> getPendingRecoveries() {
        List<RecoveryLog> logs = recoveryService.getPendingRecoveries();
        List<RecoveryLogDTO> dtos = logs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/failed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RecoveryLogDTO>> getFailedRecoveries() {
        List<RecoveryLog> logs = recoveryService.getFailedRecoveries();
        List<RecoveryLogDTO> dtos = logs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/latest/{recoveryToken}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RecoveryLogDTO> getLatestRecoveryLog(@PathVariable String recoveryToken) {
        return recoveryService.getLatestRecoveryLog(recoveryToken)
                .map(log -> ResponseEntity.ok(convertToDTO(log)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Recovery Service is healthy");
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> getStats() {
        // Return basic stats
        return ResponseEntity.ok("Recovery Service Statistics");
    }

    private RecoveryLogDTO convertToDTO(RecoveryLog log) {
        RecoveryLogDTO dto = new RecoveryLogDTO();
        dto.setId(log.getId());
        dto.setServiceName(log.getServiceName());
        dto.setEntityType(log.getEntityType());
        dto.setEntityId(log.getEntityId());
        dto.setOperationType(log.getOperationType());
        dto.setOperationData(log.getOperationData());
        dto.setRecoveryToken(log.getRecoveryToken());
        dto.setTimestamp(log.getTimestamp());
        dto.setPerformedBy(log.getPerformedBy());
        dto.setStatus(log.getStatus().toString());
        dto.setRetryCount(log.getRetryCount());
        dto.setLastRetryTime(log.getLastRetryTime());
        dto.setErrorMessage(log.getErrorMessage());
        dto.setCompletedAt(log.getCompletedAt());
        return dto;
    }
}