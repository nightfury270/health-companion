package com.smarthealth.repository;

import com.smarthealth.entity.HealthRecord;
import com.smarthealth.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for HealthRecord entity
 * 
 * Provides data access methods for health record management
 * 
 * @author Smart Health Team
 */
@Repository
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Long> {

    /**
     * Find health records by user
     */
    List<HealthRecord> findByUser(User user);

    /**
     * Find health records by user with pagination
     */
    Page<HealthRecord> findByUser(User user, Pageable pageable);

    /**
     * Find health records by user and record type
     */
    List<HealthRecord> findByUserAndRecordType(User user, HealthRecord.RecordType recordType);

    /**
     * Find latest health record by user and record type
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user AND hr.recordType = :recordType " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findLatestByUserAndRecordType(@Param("user") User user, 
                                                   @Param("recordType") HealthRecord.RecordType recordType);

    /**
     * Find health records within date range
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.recordedAt BETWEEN :startDate AND :endDate ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findByUserAndDateRange(@Param("user") User user,
                                            @Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);

    /**
     * Find recent health records by user
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.recordedAt >= :since ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findRecentByUser(@Param("user") User user, 
                                      @Param("since") LocalDateTime since);

    /**
     * Find health records with abnormal vital signs
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND ((hr.systolicPressure IS NOT NULL AND (hr.systolicPressure > 140 OR hr.systolicPressure < 90)) " +
           "OR (hr.diastolicPressure IS NOT NULL AND (hr.diastolicPressure > 90 OR hr.diastolicPressure < 60)) " +
           "OR (hr.heartRate IS NOT NULL AND (hr.heartRate > 100 OR hr.heartRate < 60)) " +
           "OR (hr.temperature IS NOT NULL AND (hr.temperature > 99 OR hr.temperature < 97))) " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findAbnormalVitalsByUser(@Param("user") User user);

    /**
     * Find health records with high blood pressure
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.systolicPressure IS NOT NULL AND hr.diastolicPressure IS NOT NULL " +
           "AND (hr.systolicPressure >= 140 OR hr.diastolicPressure >= 90) " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findHighBloodPressureRecords(@Param("user") User user);

    /**
     * Find health records with abnormal heart rate
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.heartRate IS NOT NULL " +
           "AND (hr.heartRate > 100 OR hr.heartRate < 60) " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findAbnormalHeartRateRecords(@Param("user") User user);

    /**
     * Find health records with fever
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.temperature IS NOT NULL AND hr.temperature > 99 " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findFeverRecords(@Param("user") User user);

    /**
     * Find latest vital signs for user
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.recordType = 'VITAL_SIGNS' " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findLatestVitalSigns(@Param("user") User user);

    /**
     * Calculate average blood pressure for user over time period
     */
    @Query("SELECT AVG(hr.systolicPressure), AVG(hr.diastolicPressure) " +
           "FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.systolicPressure IS NOT NULL AND hr.diastolicPressure IS NOT NULL " +
           "AND hr.recordedAt >= :since")
    Object[] calculateAverageBloodPressure(@Param("user") User user, 
                                         @Param("since") LocalDateTime since);

    /**
     * Calculate average heart rate for user over time period
     */
    @Query("SELECT AVG(hr.heartRate) FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.heartRate IS NOT NULL AND hr.recordedAt >= :since")
    Double calculateAverageHeartRate(@Param("user") User user, 
                                   @Param("since") LocalDateTime since);

    /**
     * Find health records by multiple users
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user IN :users " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findByUsers(@Param("users") List<User> users);

    /**
     * Count health records by user and record type
     */
    long countByUserAndRecordType(User user, HealthRecord.RecordType recordType);

    /**
     * Find health records with notes
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.notes IS NOT NULL AND hr.notes != '' " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findRecordsWithNotes(@Param("user") User user);

    /**
     * Find health records by date range for multiple users
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user IN :users " +
           "AND hr.recordedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findByUsersAndDateRange(@Param("users") List<User> users,
                                             @Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);

    /**
     * Find health records with weight tracking
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.weight IS NOT NULL " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findWeightRecords(@Param("user") User user);

    /**
     * Find health records with blood sugar tracking
     */
    @Query("SELECT hr FROM HealthRecord hr WHERE hr.user = :user " +
           "AND hr.bloodSugar IS NOT NULL " +
           "ORDER BY hr.recordedAt DESC")
    List<HealthRecord> findBloodSugarRecords(@Param("user") User user);
}
