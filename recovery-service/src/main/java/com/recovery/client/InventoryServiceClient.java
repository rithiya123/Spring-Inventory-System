package com.recovery.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "inventory-service", url = "${inventory.service.url}")
public interface InventoryServiceClient {

    @PostMapping("/api/inventory/recover/{recoveryToken}")
    void recoverInventoryItem(
            @PathVariable("recoveryToken") String recoveryToken,
            @RequestHeader("Authorization") String authorization
    );
}