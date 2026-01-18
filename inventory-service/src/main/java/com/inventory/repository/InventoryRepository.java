package com.inventory.repository;

import com.inventory.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {

    Optional<InventoryItem> findBySku(String sku);

    Optional<InventoryItem> findByRecoveryToken(String recoveryToken);

    List<InventoryItem> findByIsDeletedFalse();

    List<InventoryItem> findByCategory(String category);

    @Query("SELECT i FROM InventoryItem i WHERE i.quantity < :threshold AND i.isDeleted = false")
    List<InventoryItem> findLowStockItems(@Param("threshold") Integer threshold);

    @Modifying
    @Query("UPDATE InventoryItem i SET i.isDeleted = true WHERE i.id = :id")
    void softDelete(@Param("id") Long id);

    @Modifying
    @Query("UPDATE InventoryItem i SET i.quantity = i.quantity + :quantity WHERE i.id = :id")
    void updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);
}