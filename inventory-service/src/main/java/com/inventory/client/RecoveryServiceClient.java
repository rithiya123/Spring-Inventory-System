package com.inventory.client;

import com.inventory.dto.RecoveryRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "recovery-service", url = "${recovery.service.url}")
public interface RecoveryServiceClient {

    @PostMapping("/api/recovery/log")
    void logRecoveryOperation(
            @RequestBody RecoveryRequestDTO recoveryRequest,
            @RequestHeader("Authorization") String authorization
    );
}