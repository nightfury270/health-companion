package com.smarthealth.repository;

import com.smarthealth.entity.Medication;
import com.smarthealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Medication entity
 * 
 * Provides data access methods for medication management
 * 
 * @author Smart Health Team
 */
@Repository
public interface MedicationRepository extends JpaRepository<Medication, Long> {

    /**
     * Find medications by user
     */
    List<Medication> findByUser(User user);

    /**
     * Find medications by user and status
     */
    List<Medication> findByUserAndStatus(User user, Medication.MedicationStatus status);

    /**
     * Find active medications by user
     */
    @Query("SELECT m FROM Medication m WHERE m.user = :user AND m.status = 'ACTIVE'")
    List<Medication> findActiveMedicationsByUser(@Param("user") User user);

    /**
     * Find medications with reminders enabled
     */
    @Query("SELECT m FROM Medication m WHERE m.user = :user AND m.reminderEnabled = true AND m.status = 'ACTIVE'")
    List<Medication> findMedicationsWithReminders(@Param("user") User user);

    /**
     * Find medications by name
     */
    List<Medication> findByNameContainingIgnoreCase(String name);

    /**
     * Find medications by prescribing doctor
     */
    List<Medication> findByPrescribingDoctorContainingIgnoreCase(String doctorName);

    /**
     * Find medications that need reminders
     */
    @Query("SELECT m FROM Medication m WHERE m.reminderEnabled = true AND m.status = 'ACTIVE' " +
           "AND (m.startDate IS NULL OR m.startDate <= :now) " +
           "AND (m.endDate IS NULL OR m.endDate > :now)")
    List<Medication> findMedicationsNeedingReminders(@Param("now") LocalDateTime now);

    /**
     * Find expired medications
     */
    @Query("SELECT m FROM Medication m WHERE m.endDate IS NOT NULL AND m.endDate < :now")
    List<Medication> findExpiredMedications(@Param("now") LocalDateTime now);

    /**
     * Count medications by user and status
     */
    long countByUserAndStatus(User user, Medication.MedicationStatus status);

    /**
     * Find medications by dosage unit
     */
    List<Medication> findByDosageUnit(Medication.DosageUnit dosageUnit);

    /**
     * Find medications by frequency unit
     */
    List<Medication> findByFrequencyUnit(Medication.FrequencyUnit frequencyUnit);
}
