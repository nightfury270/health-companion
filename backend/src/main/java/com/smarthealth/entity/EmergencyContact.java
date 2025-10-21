package com.smarthealth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Emergency Contact entity for storing user emergency contacts
 * 
 * Manages emergency contact information and notification preferences
 * 
 * @author Smart Health Team
 */
@Entity
@Table(name = "emergency_contacts")
@EntityListeners(AuditingEntityListener.class)
public class EmergencyContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank
    @Size(max = 100)
    private String name;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String phoneNumber;

    @Email
    @Size(max = 100)
    private String email;

    @Size(max = 200)
    private String address;

    @Enumerated(EnumType.STRING)
        private RelationshipType relationship = RelationshipType.OTHER;

    @Enumerated(EnumType.STRING)
        private ContactPriority priority = ContactPriority.NORMAL;

        private Boolean smsEnabled = true;

        private Boolean emailEnabled = false;

        private Boolean callEnabled = true;

        private Boolean isActive = true;

    @Size(max = 500)
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "last_notified")
    private LocalDateTime lastNotified;

    /**
     * Enum for relationship types
     */
    public enum RelationshipType {
        SPOUSE,
        PARENT,
        CHILD,
        SIBLING,
        FAMILY,
        FRIEND,
        DOCTOR,
        NURSE,
        CAREGIVER,
        NEIGHBOR,
        COLLEAGUE,
        OTHER
    }

    /**
     * Enum for contact priority
     */
    public enum ContactPriority {
        PRIMARY,    // First to be contacted
        SECONDARY,  // Contacted if primary is unavailable
        TERTIARY,   // Contacted as backup
        NORMAL      // Standard priority
    }

    /**
     * Check if contact can receive SMS
     */
    public boolean canReceiveSMS() {
        return isActive && smsEnabled && phoneNumber != null && !phoneNumber.isEmpty();
    }

    /**
     * Check if contact can receive email
     */
    public boolean canReceiveEmail() {
        return isActive && emailEnabled && email != null && !email.isEmpty();
    }

    /**
     * Check if contact can receive calls
     */
    public boolean canReceiveCall() {
        return isActive && callEnabled && phoneNumber != null && !phoneNumber.isEmpty();
    }

    /**
     * Get full contact information
     */
    public String getFullContactInfo() {
        StringBuilder info = new StringBuilder();
        info.append(name);
        
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            info.append(" (").append(phoneNumber).append(")");
        }
        
        if (email != null && !email.isEmpty()) {
            info.append(" - ").append(email);
        }
        
        return info.toString();
    }

    /**
     * Check if contact was recently notified (within last hour)
     */
    public boolean wasRecentlyNotified() {
        if (lastNotified == null) {
            return false;
        }
        
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        return lastNotified.isAfter(oneHourAgo);
    }

    /**
     * Mark as notified
     */
    public void markAsNotified() {
        this.lastNotified = LocalDateTime.now();
    }

    /**
     * Get notification methods available
     */
    public String getAvailableNotificationMethods() {
        StringBuilder methods = new StringBuilder();
        
        if (canReceiveCall()) {
            methods.append("Call");
        }
        
        if (canReceiveSMS()) {
            if (methods.length() > 0) methods.append(", ");
            methods.append("SMS");
        }
        
        if (canReceiveEmail()) {
            if (methods.length() > 0) methods.append(", ");
            methods.append("Email");
        }
        
        return methods.toString();
    }
}
