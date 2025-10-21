package com.smarthealth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Condition entity for medical conditions database
 * 
 * Stores medical conditions and their information for symptom checking
 * 
 * @author Smart Health Team
 */
@Entity
@Table(name = "conditions")
@EntityListeners(AuditingEntityListener.class)
public class Condition {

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
        private ConditionSeverity severity = ConditionSeverity.MEDIUM;

    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "when_to_seek_help", columnDefinition = "TEXT")
    private String whenToSeekHelp;

        private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Enum for condition severity levels
     */
    public enum ConditionSeverity {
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
     * Check if condition is critical
     */
    public boolean isCritical() {
        return severity == ConditionSeverity.CRITICAL;
    }

    /**
     * Check if condition requires immediate attention
     */
    public boolean requiresImmediateAttention() {
        return severity == ConditionSeverity.HIGH || severity == ConditionSeverity.CRITICAL;
    }

    /**
     * Check if condition has recommendations
     */
    public boolean hasRecommendations() {
        return recommendations != null && !recommendations.trim().isEmpty();
    }

    /**
     * Check if condition has seek help information
     */
    public boolean hasSeekHelpInfo() {
        return whenToSeekHelp != null && !whenToSeekHelp.trim().isEmpty();
    }
}
