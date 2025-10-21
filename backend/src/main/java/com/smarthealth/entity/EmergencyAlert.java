package com.smarthealth.entity;

import java.util.Objects;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Emergency Alert entity for tracking emergency situations
 * 
 * Manages emergency alerts and their status
 * 
 * @author Smart Health Team
 */
@Entity
@Table(name = "emergency_alerts")
@EntityListeners(AuditingEntityListener.class)
public class EmergencyAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull
    private User user;

    @Enumerated(EnumType.STRING)
    @NotNull
    private AlertType alertType;

    private Double latitude;
    private Double longitude;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    private AlertStatus status = AlertStatus.PENDING;

    @Column(name = "sent_to_contacts", columnDefinition = "TEXT")
    private String sentToContacts; // JSON array of contact IDs

    private Boolean sentToEmergencyServices = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Enum for alert types
     */
    public enum AlertType {
        SOS,
        FALL_DETECTED,
        MEDICAL_EMERGENCY,
        PANIC_BUTTON,
        AUTOMATIC
    }

    /**
     * Enum for alert status
     */
    public enum AlertStatus {
        PENDING,
        SENT,
        DELIVERED,
        FAILED
    }

    /**
     * Check if alert has location data
     */
    public boolean hasLocation() {
        return latitude != null && longitude != null;
    }

    /**
     * Check if alert is recent (within last hour)
     */
    public boolean isRecent() {
        if (createdAt == null) {
            return false;
        }
        
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        return createdAt.isAfter(oneHourAgo);
    }

    /**
     * Check if alert needs follow-up
     */
    public boolean needsFollowUp() {
        return status == AlertStatus.SENT && isRecent();
    }

    // Default constructor
    public EmergencyAlert() {}

    // Constructor with parameters
    public EmergencyAlert(User user, AlertType alertType, Double latitude, Double longitude, String message) {
        this.user = user;
        this.alertType = alertType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.message = message;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public void setAlertType(AlertType alertType) {
        this.alertType = alertType;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public String getSentToContacts() {
        return sentToContacts;
    }

    public void setSentToContacts(String sentToContacts) {
        this.sentToContacts = sentToContacts;
    }

    public Boolean getSentToEmergencyServices() {
        return sentToEmergencyServices;
    }

    public void setSentToEmergencyServices(Boolean sentToEmergencyServices) {
        this.sentToEmergencyServices = sentToEmergencyServices;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // equals, hashCode, and toString methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmergencyAlert that = (EmergencyAlert) o;
        return java.util.Objects.equals(id, that.id) &&
               java.util.Objects.equals(user, that.user) &&
               java.util.Objects.equals(alertType, that.alertType) &&
               java.util.Objects.equals(latitude, that.latitude) &&
               java.util.Objects.equals(longitude, that.longitude) &&
               java.util.Objects.equals(message, that.message) &&
               java.util.Objects.equals(status, that.status) &&
               java.util.Objects.equals(sentToContacts, that.sentToContacts) &&
               java.util.Objects.equals(sentToEmergencyServices, that.sentToEmergencyServices) &&
               java.util.Objects.equals(createdAt, that.createdAt) &&
               java.util.Objects.equals(updatedAt, that.updatedAt);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, user, alertType, latitude, longitude, message, status, sentToContacts, sentToEmergencyServices, createdAt, updatedAt);
    }

    @Override
    public String toString() {
        return "EmergencyAlert{" +
                "id=" + id +
                ", user=" + user +
                ", alertType=" + alertType +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", message='" + message + '\'' +
                ", status=" + status +
                ", sentToContacts='" + sentToContacts + '\'' +
                ", sentToEmergencyServices=" + sentToEmergencyServices +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}