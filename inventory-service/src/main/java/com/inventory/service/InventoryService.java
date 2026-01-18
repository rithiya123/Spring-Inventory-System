package com.inventory.service;

import com.inventory.client.RecoveryServiceClient;
import com.inventory.dto.InventoryItemDTO;
import com.inventory.dto.RecoveryRequestDTO;
import com.inventory.entity.InventoryItem;
import com.inventory.repository.InventoryRepository;
import com.inventory.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private RecoveryServiceClient recoveryServiceClient;

    public List<InventoryItem> getAllItems() {
        return inventoryRepository.findByIsDeletedFalse();
    }

    public Optional<InventoryItem> getItemById(Long id) {
        return inventoryRepository.findById(id)
                .filter(item -> !item.getIsDeleted());
    }

    public Optional<InventoryItem> getItemBySku(String sku) {
        return inventoryRepository.findBySku(sku)
                .filter(item -> !item.getIsDeleted());
    }

    public Optional<InventoryItem> getItemByRecoveryToken(String recoveryToken) {
        return inventoryRepository.findByRecoveryToken(recoveryToken);
    }

    @Transactional
    public InventoryItem createItem(InventoryItemDTO itemDTO, String authorizationHeader) {
        // Check if SKU already exists
        if (inventoryRepository.findBySku(itemDTO.getSku()).isPresent()) {
            throw new RuntimeException("SKU already exists: " + itemDTO.getSku());
        }

        InventoryItem item = new InventoryItem();
        item.setName(itemDTO.getName());
        item.setSku(itemDTO.getSku());
        item.setDescription(itemDTO.getDescription());
        item.setQuantity(itemDTO.getQuantity());
        item.setPrice(itemDTO.getPrice());
        item.setCategory(itemDTO.getCategory());

        // Set audit info
        String username = extractUsernameFromToken(authorizationHeader);
        item.setCreatedBy(username);
        item.setLastModifiedBy(username);

        InventoryItem savedItem = inventoryRepository.save(item);

        // Log recovery operation
        logRecoveryOperation(savedItem, "CREATE", authorizationHeader);

        return savedItem;
    }

    @Transactional
    public InventoryItem updateItem(Long id, InventoryItemDTO itemDTO, String authorizationHeader) {
        InventoryItem existingItem = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));

        // Check if item is deleted
        if (existingItem.getIsDeleted()) {
            throw new RuntimeException("Cannot update deleted item");
        }

        // Store old data for recovery log
        String oldData = existingItem.getAuditInfo();

        // Update fields
        existingItem.setName(itemDTO.getName());
        existingItem.setDescription(itemDTO.getDescription());
        existingItem.setQuantity(itemDTO.getQuantity());
        existingItem.setPrice(itemDTO.getPrice());
        existingItem.setCategory(itemDTO.getCategory());
        existingItem.setLastModifiedBy(extractUsernameFromToken(authorizationHeader));

        InventoryItem updatedItem = inventoryRepository.save(existingItem);

        // Log recovery operation with old and new data
        String operationData = String.format("OLD: %s, NEW: %s", oldData, updatedItem.getAuditInfo());
        logRecoveryOperation(updatedItem, "UPDATE", authorizationHeader, operationData);

        return updatedItem;
    }

    @Transactional
    public void deleteItem(Long id, String authorizationHeader) {
        InventoryItem item = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));

        if (item.getIsDeleted()) {
            throw new RuntimeException("Item already deleted");
        }

        // Soft delete
        item.setIsDeleted(true);
        item.setLastModifiedBy(extractUsernameFromToken(authorizationHeader));
        inventoryRepository.save(item);

        // Log recovery operation
        logRecoveryOperation(item, "DELETE", authorizationHeader);
    }

    @Transactional
    public InventoryItem recoverItem(String recoveryToken, String authorizationHeader) {
        InventoryItem item = inventoryRepository.findByRecoveryToken(recoveryToken)
                .orElseThrow(() -> new RuntimeException("Item not found with recovery token: " + recoveryToken));

        // If item was deleted, undelete it
        if (item.getIsDeleted()) {
            item.setIsDeleted(false);
            item.setLastModifiedBy(extractUsernameFromToken(authorizationHeader));
            item = inventoryRepository.save(item);

            // Log recovery operation
            logRecoveryOperation(item, "RECOVER", authorizationHeader);
        }

        return item;
    }

    @Transactional
    public InventoryItem updateQuantity(Long id, Integer quantityChange, String authorizationHeader) {
        InventoryItem item = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));

        if (item.getIsDeleted()) {
            throw new RuntimeException("Cannot update quantity of deleted item");
        }

        int newQuantity = item.getQuantity() + quantityChange;
        if (newQuantity < 0) {
            throw new RuntimeException("Quantity cannot be negative");
        }

        String oldData = item.getAuditInfo();
        item.setQuantity(newQuantity);
        item.setLastModifiedBy(extractUsernameFromToken(authorizationHeader));

        InventoryItem updatedItem = inventoryRepository.save(item);

        // Log recovery operation
        String operationData = String.format("Quantity change: %+d. OLD: %s, NEW: %s",
                quantityChange, oldData, updatedItem.getAuditInfo());
        logRecoveryOperation(updatedItem, "QUANTITY_UPDATE", authorizationHeader, operationData);

        return updatedItem;
    }

    public List<InventoryItem> getLowStockItems(Integer threshold) {
        return inventoryRepository.findLowStockItems(threshold);
    }

    private String extractUsernameFromToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            return jwtTokenProvider.getUsernameFromToken(token);
        }
        return "system";
    }

    private void logRecoveryOperation(InventoryItem item, String operationType, String authorizationHeader) {
        logRecoveryOperation(item, operationType, authorizationHeader, item.getAuditInfo());
    }

    private void logRecoveryOperation(InventoryItem item, String operationType,
                                      String authorizationHeader, String operationData) {
        try {
            RecoveryRequestDTO recoveryRequest = new RecoveryRequestDTO(
                    item.getRecoveryToken(),
                    operationType,
                    operationData,
                    extractUsernameFromToken(authorizationHeader)
            );

            recoveryServiceClient.logRecoveryOperation(recoveryRequest, authorizationHeader);
        } catch (Exception e) {
            // Log the error but don't fail the main operation
            System.err.println("Failed to log recovery operation: " + e.getMessage());
            // In production, you might want to use a proper logging framework
            // and implement a retry mechanism
        }
    }
}