package com.inventory.controller;

import com.inventory.dto.InventoryItemDTO;
import com.inventory.entity.InventoryItem;
import com.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*", maxAge = 3600)
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<InventoryItem>> getAllItems() {
        List<InventoryItem> items = inventoryService.getAllItems();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> getItemById(@PathVariable Long id) {
        Optional<InventoryItem> item = inventoryService.getItemById(id);
        return item.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sku/{sku}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> getItemBySku(@PathVariable String sku) {
        Optional<InventoryItem> item = inventoryService.getItemBySku(sku);
        return item.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> createItem(@Valid @RequestBody InventoryItemDTO itemDTO,
                                                    @RequestHeader("Authorization") String authorization) {
        InventoryItem createdItem = inventoryService.createItem(itemDTO, authorization);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> updateItem(@PathVariable Long id,
                                                    @Valid @RequestBody InventoryItemDTO itemDTO,
                                                    @RequestHeader("Authorization") String authorization) {
        try {
            InventoryItem updatedItem = inventoryService.updateItem(id, itemDTO, authorization);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id,
                                           @RequestHeader("Authorization") String authorization) {
        try {
            inventoryService.deleteItem(id, authorization);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/recover/{recoveryToken}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> recoverItem(@PathVariable String recoveryToken,
                                                     @RequestHeader("Authorization") String authorization) {
        try {
            InventoryItem recoveredItem = inventoryService.recoverItem(recoveryToken, authorization);
            return ResponseEntity.ok(recoveredItem);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PatchMapping("/{id}/quantity")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> updateQuantity(@PathVariable Long id,
                                                        @RequestParam Integer change,
                                                        @RequestHeader("Authorization") String authorization) {
        try {
            InventoryItem updatedItem = inventoryService.updateQuantity(id, change, authorization);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<InventoryItem>> getLowStockItems(@RequestParam(defaultValue = "10") Integer threshold) {
        List<InventoryItem> lowStockItems = inventoryService.getLowStockItems(threshold);
        return ResponseEntity.ok(lowStockItems);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "inventory-service");
        health.put("timestamp", System.currentTimeMillis());
        health.put("database", "connected"); // You would actually check DB connection
        return ResponseEntity.ok(health);
    }
}