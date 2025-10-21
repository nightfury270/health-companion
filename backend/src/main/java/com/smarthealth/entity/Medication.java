package com.smarthealth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Medication entity for tracking user medications
 * 
 * Manages medication schedules, dosages, and reminders
 * 
 * @author Smart Health Team
 */
@Entity
@Table(name = "medications")
@EntityListeners(AuditingEntityListener.class)
public class Medication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull
    private User user;

    @NotBlank
    @Size(max = 200)
    private String name;

    @Size(max = 500)
    private String description;

    @NotBlank
    @Size(max = 100)
    private String dosage;

    @Enumerated(EnumType.STRING)
    @NotNull
    private DosageUnit dosageUnit;

    @Positive
    private Integer frequency; // Times per day

    @Enumerated(EnumType.STRING)
    @NotNull
    private FrequencyUnit frequencyUnit;

    private LocalTime firstDoseTime;

    private LocalTime lastDoseTime;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Size(max = 500)
    private String instructions;

    @Size(max = 200)
    private String prescribingDoctor;

    @Enumerated(EnumType.STRING)
        private MedicationStatus status = MedicationStatus.ACTIVE;

        private Boolean reminderEnabled = true;

    @Column(name = "reminder_minutes_before")
        private Integer reminderMinutesBefore = 15;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Enum for dosage units
     */
    public enum DosageUnit {
        MG,      // Milligrams
        G,       // Grams
        ML,      // Milliliters
        L,       // Liters
        TABLET,  // Tablets
        CAPSULE, // Capsules
        DROP,    // Drops
        PUFF,    // Puffs (inhaler)
        PATCH,   // Patches
        UNIT,    // Units (insulin)
        MCG,     // Micrograms
        IU       // International Units
    }

    /**
     * Enum for frequency units
     */
    public enum FrequencyUnit {
        PER_DAY,
        PER_WEEK,
        PER_MONTH,
        AS_NEEDED,
        TWICE_DAILY,
        THREE_TIMES_DAILY,
        FOUR_TIMES_DAILY,
        EVERY_OTHER_DAY,
        WEEKLY,
        MONTHLY
    }

    /**
     * Enum for medication status
     */
    public enum MedicationStatus {
        ACTIVE,
        PAUSED,
        COMPLETED,
        DISCONTINUED,
        EXPIRED
    }

    /**
     * Check if medication is currently active
     */
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return status == MedicationStatus.ACTIVE 
            && (startDate == null || startDate.isBefore(now) || startDate.isEqual(now))
            && (endDate == null || endDate.isAfter(now));
    }

    /**
     * Check if medication needs a reminder
     */
    public boolean needsReminder() {
        return isActive() && reminderEnabled && firstDoseTime != null;
    }

    /**
     * Get next reminder time
     */
    public LocalDateTime getNextReminderTime() {
        if (!needsReminder()) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalTime currentTime = now.toLocalTime();

        // If current time is before first dose time, remind today
        if (currentTime.isBefore(firstDoseTime)) {
            return now.toLocalDate().atTime(firstDoseTime).minusMinutes(reminderMinutesBefore);
        }

        // Otherwise, remind tomorrow
        return now.toLocalDate().plusDays(1).atTime(firstDoseTime).minusMinutes(reminderMinutesBefore);
    }

    /**
     * Check if medication is overdue
     */
    public boolean isOverdue() {
        if (!isActive() || lastDoseTime == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextDoseTime = getNextDoseTime();

        return nextDoseTime != null && nextDoseTime.isBefore(now);
    }

    /**
     * Get next dose time based on frequency
     */
    public LocalDateTime getNextDoseTime() {
        if (!isActive() || firstDoseTime == null || frequency == null) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalTime currentTime = now.toLocalTime();

        // Calculate interval between doses in hours
        int hoursBetweenDoses = 24 / frequency;

        LocalTime nextDoseTime = firstDoseTime;
        
        // Find the next dose time today
        while (nextDoseTime.isBefore(currentTime) || nextDoseTime.equals(currentTime)) {
            nextDoseTime = nextDoseTime.plusHours(hoursBetweenDoses);
        }

        // If we've passed all doses for today, next dose is tomorrow
        if (nextDoseTime.equals(firstDoseTime.plusHours(hoursBetweenDoses))) {
            return now.toLocalDate().plusDays(1).atTime(nextDoseTime);
        }

        return now.toLocalDate().atTime(nextDoseTime);
    }

    /**
     * Get display name with dosage
     */
    public String getDisplayName() {
        return name + " " + dosage + " " + dosageUnit.name().toLowerCase();
    }
}
