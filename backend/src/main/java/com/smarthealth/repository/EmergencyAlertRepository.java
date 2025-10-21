package com.smarthealth.repository;

import com.smarthealth.entity.EmergencyAlert;
import com.smarthealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for EmergencyAlert entity
 * 
 * Provides data access methods for emergency alert management
 * 
 * @author Smart Health Team
 */
@Repository
public interface EmergencyAlertRepository extends JpaRepository<EmergencyAlert, Long> {

    /**
     * Find emergency alerts by user
     */
    List<EmergencyAlert> findByUser(User user);

    /**
     * Find emergency alerts by user ID
     */
    @Query("SELECT ea FROM EmergencyAlert ea WHERE ea.user.id = :userId")
    List<EmergencyAlert> findByUserId(@Param("userId") Long userId);

    /**
     * Find emergency alerts by status
     */
    List<EmergencyAlert> findByStatus(EmergencyAlert.AlertStatus status);

    /**
     * Find emergency alerts by type
     */
    List<EmergencyAlert> findByAlertType(EmergencyAlert.AlertType alertType);

    /**
     * Find recent emergency alerts
     */
    @Query("SELECT ea FROM EmergencyAlert ea WHERE ea.createdAt >= :since ORDER BY ea.createdAt DESC")
    List<EmergencyAlert> findRecentAlerts(@Param("since") LocalDateTime since);

    /**
     * Find emergency alerts by user and status
     */
    @Query("SELECT ea FROM EmergencyAlert ea WHERE ea.user = :user AND ea.status = :status")
    List<EmergencyAlert> findByUserAndStatus(@Param("user") User user, @Param("status") EmergencyAlert.AlertStatus status);

    /**
     * Find pending emergency alerts
     */
    @Query("SELECT ea FROM EmergencyAlert ea WHERE ea.status = 'PENDING' ORDER BY ea.createdAt ASC")
    List<EmergencyAlert> findPendingAlerts();

    /**
     * Find failed emergency alerts
     */
    @Query("SELECT ea FROM EmergencyAlert ea WHERE ea.status = 'FAILED' ORDER BY ea.createdAt DESC")
    List<EmergencyAlert> findFailedAlerts();

    /**
     * Count emergency alerts by user
     */
    long countByUser(User user);

    /**
     * Find emergency alerts with location data
     */
    @Query("SELECT ea FROM EmergencyAlert ea WHERE ea.latitude IS NOT NULL AND ea.longitude IS NOT NULL")
    List<EmergencyAlert> findAlertsWithLocation();

    /**
     * Find emergency alerts within date range
     */
    @Query("SELECT ea FROM EmergencyAlert ea WHERE ea.createdAt BETWEEN :startDate AND :endDate ORDER BY ea.createdAt DESC")
    List<EmergencyAlert> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
