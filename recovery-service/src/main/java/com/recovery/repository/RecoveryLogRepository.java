package com.recovery.repository;

import com.recovery.entity.RecoveryLog;
import com.recovery.entity.RecoveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecoveryLogRepository extends JpaRepository<RecoveryLog, Long> {

    List<RecoveryLog> findByRecoveryToken(String recoveryToken);

    List<RecoveryLog> findByEntityId(String entityId);

    List<RecoveryLog> findByStatus(RecoveryStatus status);

    List<RecoveryLog> findByStatusAndRetryCountLessThan(RecoveryStatus status, Integer maxRetries);

    List<RecoveryLog> findByStatusAndLastRetryTimeBefore(RecoveryStatus status, LocalDateTime time);

    Optional<RecoveryLog> findFirstByRecoveryTokenOrderByTimestampDesc(String recoveryToken);

    @Query("SELECT r FROM RecoveryLog r WHERE r.status IN :statuses ORDER BY r.timestamp DESC")
    List<RecoveryLog> findByStatusIn(@Param("statuses") List<RecoveryStatus> statuses);

    @Modifying
    @Query("UPDATE RecoveryLog r SET r.status = :status, r.errorMessage = :errorMessage, " +
            "r.retryCount = r.retryCount + 1, r.lastRetryTime = :now WHERE r.id = :id")
    void updateForRetry(@Param("id") Long id, @Param("status") RecoveryStatus status,
                        @Param("errorMessage") String errorMessage, @Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE RecoveryLog r SET r.status = :status, r.completedAt = :now WHERE r.id = :id")
    void markAsCompleted(@Param("id") Long id, @Param("status") RecoveryStatus status,
                         @Param("now") LocalDateTime now);
}