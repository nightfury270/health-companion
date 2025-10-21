package com.smarthealth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Symptom entity for medical symptoms database
 * 
 * Stores symptoms and their metadata for symptom checking
 * 
 * @ sens health Team
 */
@Entity
@Table(name = "symptoms")
@EntityListeners(AuditingEntityListener.class)
public class Symptom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 100)
    private String category;

    @Enumerated(EnumType.STRING)
        private SymptomSeverity severity = SymptomSeverity.MEDIUM;

        private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Enum for symptom severity levels
     */
    public enum SymptomSeverity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    /**
     * Get severity color for UI display
     */
    public String getSeverityColor() {
        switch (severity) {
            case LOW: return "green";
            case MEDIUM: return "orange";
            case HIGH: return "red";
            case CRITICAL: return "darkred";
            default: return "gray";
        }
    }

    /**
     * Check if symptom is critical
     */
    public boolean isCritical() {
        return severity == SymptomSeverity.CRITICAL;
    }

    /**
     * Check if symptom is high priority
     */
    public boolean isHighPriority() {
        return severity == SymptomSeverity.HIGH || severity == SymptomSeverity.CRITICAL;
    }
}
