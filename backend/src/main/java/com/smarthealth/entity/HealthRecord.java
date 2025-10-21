package com.smarthealth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Health Record entity for storing user health data
 * 
 * Tracks vital signs, measurements, and health metrics
 * 
 * @author Smart Health Team
 */
@Entity
@Table(name = "health_records")
@EntityListeners(AuditingEntityListener.class)
public class HealthRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull
    private User user;

    @Enumerated(EnumType.STRING)
    @NotNull
    private RecordType recordType;

    @DecimalMin(value = "0.0", message = "Value must be positive")
    private BigDecimal systolicPressure;

    @DecimalMin(value = "0.0", message = "Value must be positive")
    private BigDecimal diastolicPressure;

    @DecimalMin(value = "30.0", message = "Heart rate too low")
    @DecimalMax(value = "220.0", message = "Heart rate too high")
    private Integer heartRate;

    @DecimalMin(value = "90.0", message = "Temperature too low")
    @DecimalMax(value = "110.0", message = "Temperature too high")
    private BigDecimal temperature;

    @DecimalMin(value = "0.0", message = "Weight must be positive")
    private BigDecimal weight;

    @DecimalMin(value = "0.0", message = "Height must be positive")
    private BigDecimal height;

    @DecimalMin(value = "0.0", message = "Blood sugar must be positive")
    private BigDecimal bloodSugar;

    @DecimalMin(value = "0.0", message = "Oxygen saturation must be positive")
    @DecimalMax(value = "100.0", message = "Oxygen saturation cannot exceed 100%")
    private BigDecimal oxygenSaturation;

    private String notes;

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Enum for record types
     */
    public enum RecordType {
        VITAL_SIGNS,
        WEIGHT_HEIGHT,
        BLOOD_SUGAR,
        OXYGEN_SATURATION,
        GENERAL_HEALTH,
        SYMPTOM_REPORT,
        MEDICATION_EFFECT,
        EXERCISE_LOG,
        SLEEP_LOG,
        MOOD_LOG
    }

    /**
     * Calculate BMI if both weight and height are available
     */
    public BigDecimal calculateBMI() {
        if (weight != null && height != null && height.compareTo(BigDecimal.ZERO) > 0) {
            // BMI = weight(kg) / height(m)^2
            // Convert height from cm to meters if needed
            BigDecimal heightInMeters = height.compareTo(BigDecimal.valueOf(3)) > 0 
                ? height.divide(BigDecimal.valueOf(100)) : height;
            
            return weight.divide(heightInMeters.pow(2), 2, BigDecimal.ROUND_HALF_UP);
        }
        return null;
    }

    /**
     * Check if blood pressure is within normal range
     */
    public boolean isNormalBloodPressure() {
        if (systolicPressure == null || diastolicPressure == null) {
            return false;
        }
        
        // Normal: Systolic < 120 and Diastolic < 80
        return systolicPressure.compareTo(BigDecimal.valueOf(120)) < 0 
            && diastolicPressure.compareTo(BigDecimal.valueOf(80)) < 0;
    }

    /**
     * Check if heart rate is within normal range (60-100 BPM)
     */
    public boolean isNormalHeartRate() {
        if (heartRate == null) {
            return false;
        }
        return heartRate >= 60 && heartRate <= 100;
    }

    /**
     * Check if temperature is within normal range (97-99°F)
     */
    public boolean isNormalTemperature() {
        if (temperature == null) {
            return false;
        }
        return temperature.compareTo(BigDecimal.valueOf(97)) >= 0 
            && temperature.compareTo(BigDecimal.valueOf(99)) <= 0;
    }

    /**
     * Get blood pressure category
     */
    public BloodPressureCategory getBloodPressureCategory() {
        if (systolicPressure == null || diastolicPressure == null) {
            return BloodPressureCategory.UNKNOWN;
        }

        BigDecimal sys = systolicPressure;
        BigDecimal dia = diastolicPressure;

        if (sys.compareTo(BigDecimal.valueOf(120)) < 0 && dia.compareTo(BigDecimal.valueOf(80)) < 0) {
            return BloodPressureCategory.NORMAL;
        } else if (sys.compareTo(BigDecimal.valueOf(130)) < 0 && dia.compareTo(BigDecimal.valueOf(80)) < 0) {
            return BloodPressureCategory.ELEVATED;
        } else if (sys.compareTo(BigDecimal.valueOf(140)) < 0 || dia.compareTo(BigDecimal.valueOf(90)) < 0) {
            return BloodPressureCategory.HIGH_STAGE_1;
        } else if (sys.compareTo(BigDecimal.valueOf(180)) < 0 || dia.compareTo(BigDecimal.valueOf(120)) < 0) {
            return BloodPressureCategory.HIGH_STAGE_2;
        } else {
            return BloodPressureCategory.HYPERTENSIVE_CRISIS;
        }
    }

    /**
     * Enum for blood pressure categories
     */
    public enum BloodPressureCategory {
        NORMAL,
        ELEVATED,
        HIGH_STAGE_1,
        HIGH_STAGE_2,
        HYPERTENSIVE_CRISIS,
        UNKNOWN
    }
}
