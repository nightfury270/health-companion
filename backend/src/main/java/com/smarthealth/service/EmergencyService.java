package com.smarthealth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.entity.EmergencyAlert;
import com.smarthealth.entity.EmergencyContact;
import com.smarthealth.entity.User;
import com.smarthealth.repository.EmergencyAlertRepository;
import com.smarthealth.repository.EmergencyContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Emergency service for handling emergency situations
 * 
 * Provides functionality for emergency alerts, contacts, and notifications
 * 
 * @author Smart Health Team
 */
@Service
@Transactional
    private static final Logger log = LoggerFactory.getLogger(EmergencyService.class);

    // Constructor
    public EmergencyService(EmergencyAlertRepository emergencyAlertRepository, EmergencyContactRepository emergencyContactRepository, NotificationService notificationService) {
        this.emergencyAlertRepository = emergencyAlertRepository;
        this.emergencyContactRepository = emergencyContactRepository;
        this.notificationService = notificationService;
    }
public class EmergencyService {

    private final EmergencyAlertRepository emergencyAlertRepository;
    private final EmergencyContactRepository emergencyContactRepository;
    private final NotificationService notificationService;

    /**
     * Trigger SOS emergency alert
     */
    public EmergencyAlert triggerSOSAlert(User user, Double latitude, Double longitude, String message) {
        log.info("Triggering SOS alert for user: {}", user.getUsername());

        EmergencyAlert alert = EmergencyAlert.builder()
                .user(user)
                .alertType(EmergencyAlert.AlertType.SOS)
                .latitude(latitude)
                .longitude(longitude)
                .message(message != null ? message : "Emergency SOS alert")
                .status(EmergencyAlert.AlertStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        EmergencyAlert savedAlert = emergencyAlertRepository.save(alert);

        // Send notifications asynchronously
        sendEmergencyNotifications(savedAlert);

        log.info("SOS alert created: {}", savedAlert.getId());
        return savedAlert;
    }

    /**
     * Get emergency contacts for user
     */
    public List<EmergencyContact> getEmergencyContacts(Long userId) {
        return emergencyContactRepository.findByUserId(userId);
    }

    /**
     * Add emergency contact
     */
    public EmergencyContact addEmergencyContact(Long userId, String name, String phoneNumber,
                                              String email, String address, EmergencyContact.RelationshipType relationship,
                                              EmergencyContact.ContactPriority priority, Boolean smsEnabled,
                                              Boolean emailEnabled, Boolean callEnabled, String notes) {
        log.info("Adding emergency contact for user: {}", userId);

        User user = new User();
        user.setId(userId);

        EmergencyContact contact = EmergencyContact.builder()
                .user(user)
                .name(name)
                .phoneNumber(phoneNumber)
                .email(email)
                .address(address)
                .relationship(relationship)
                .priority(priority)
                .smsEnabled(smsEnabled != null ? smsEnabled : true)
                .emailEnabled(emailEnabled != null ? emailEnabled : false)
                .callEnabled(callEnabled != null ? callEnabled : true)
                .notes(notes)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        return emergencyContactRepository.save(contact);
    }

    /**
     * Update emergency contact
     */
    public EmergencyContact updateEmergencyContact(Long contactId, String name, String phoneNumber,
                                                 String email, String address, EmergencyContact.RelationshipType relationship,
                                                 EmergencyContact.ContactPriority priority, Boolean smsEnabled,
                                                 Boolean emailEnabled, Boolean callEnabled, String notes) {
        log.info("Updating emergency contact: {}", contactId);

        EmergencyContact contact = emergencyContactRepository.findById(contactId)
                .orElseThrow(() -> new RuntimeException("Emergency contact not found"));

        if (name != null) contact.setName(name);
        if (phoneNumber != null) contact.setPhoneNumber(phoneNumber);
        if (email != null) contact.setEmail(email);
        if (address != null) contact.setAddress(address);
        if (relationship != null) contact.setRelationship(relationship);
        if (priority != null) contact.setPriority(priority);
        if (smsEnabled != null) contact.setSmsEnabled(smsEnabled);
        if (emailEnabled != null) contact.setEmailEnabled(emailEnabled);
        if (callEnabled != null) contact.setCallEnabled(callEnabled);
        if (notes != null) contact.setNotes(notes);

        contact.setUpdatedAt(LocalDateTime.now());

        return emergencyContactRepository.save(contact);
    }

    /**
     * Delete emergency contact
     */
    public void deleteEmergencyContact(Long contactId) {
        log.info("Deleting emergency contact: {}", contactId);

        EmergencyContact contact = emergencyContactRepository.findById(contactId)
                .orElseThrow(() -> new RuntimeException("Emergency contact not found"));

        contact.setIsActive(false);
        contact.setUpdatedAt(LocalDateTime.now());

        emergencyContactRepository.save(contact);
    }

    /**
     * Get emergency alerts for user
     */
    public List<EmergencyAlert> getEmergencyAlerts(Long userId) {
        return emergencyAlertRepository.findByUserId(userId);
    }

    /**
     * Get emergency alert by ID
     */
    public Optional<EmergencyAlert> getEmergencyAlert(Long alertId) {
        return emergencyAlertRepository.findById(alertId);
    }

    /**
     * Update emergency alert status
     */
    public EmergencyAlert updateAlertStatus(Long alertId, EmergencyAlert.AlertStatus status) {
        log.info("Updating alert status: {} to {}", alertId, status);

        EmergencyAlert alert = emergencyAlertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Emergency alert not found"));

        alert.setStatus(status);
        alert.setUpdatedAt(LocalDateTime.now());

        return emergencyAlertRepository.save(alert);
    }

    /**
     * Get emergency services information
     */
    public EmergencyServicesInfo getEmergencyServices(Double latitude, Double longitude) {
        EmergencyServicesInfo servicesInfo = new EmergencyServicesInfo();
        
        servicesInfo.setEmergencyNumber("911");
        servicesInfo.setPoliceNumber("911");
        servicesInfo.setFireNumber("911");
        servicesInfo.setAmbulanceNumber("911");
        
        if (latitude != null && longitude != null) {
            servicesInfo.setLatitude(latitude);
            servicesInfo.setLongitude(longitude);
        }
        
        return servicesInfo;
    }

    /**
     * Test emergency notification
     */
    public boolean testEmergencyNotification(Long userId, String phoneNumber) {
        try {
            // Send test SMS
            notificationService.sendSMS(phoneNumber, "Test emergency notification from Smart Health Companion");
            return true;
        } catch (Exception e) {
            log.error("Failed to send test notification", e);
            return false;
        }
    }

    /**
     * Get emergency statistics
     */
    public EmergencyStatistics getEmergencyStatistics(Long userId) {
        List<EmergencyAlert> alerts = getEmergencyAlerts(userId);
        List<EmergencyContact> contacts = getEmergencyContacts(userId);

        EmergencyStatistics stats = new EmergencyStatistics();
        stats.setTotalAlerts(alerts.size());
        stats.setActiveContacts((int) contacts.stream().filter(EmergencyContact::getIsActive).count());
        stats.setRecentAlerts((int) alerts.stream().filter(alert -> 
            alert.getCreatedAt().isAfter(LocalDateTime.now().minusDays(30))).count());

        return stats;
    }

    /**
     * Send emergency notifications
     */
    private void sendEmergencyNotifications(EmergencyAlert alert) {
        try {
            // Get emergency contacts
            List<EmergencyContact> contacts = emergencyContactRepository.findActiveContactsByUser(alert.getUser());

            // Send SMS notifications
            for (EmergencyContact contact : contacts) {
                if (contact.canReceiveSMS()) {
                    String message = String.format(
                        "EMERGENCY ALERT: %s needs immediate assistance. Location: %s, %s. Please call emergency services if you cannot reach them.",
                        alert.getUser().getFullName(),
                        alert.getLatitude(),
                        alert.getLongitude()
                    );
                    
                    notificationService.sendSMS(contact.getPhoneNumber(), message);
                }
            }

            // Update alert status
            alert.setStatus(EmergencyAlert.AlertStatus.SENT);
            emergencyAlertRepository.save(alert);

        } catch (Exception e) {
            log.error("Failed to send emergency notifications", e);
            alert.setStatus(EmergencyAlert.AlertStatus.FAILED);
            emergencyAlertRepository.save(alert);
        }
    }

    /**
     * Data class for emergency services information
     */
    public static class EmergencyServicesInfo {
        private String emergencyNumber;
        private String policeNumber;
        private String fireNumber;
        private String ambulanceNumber;
        private Double latitude;
        private Double longitude;

        // Getters and setters
        public String getEmergencyNumber() { return emergencyNumber; }
        public void setEmergencyNumber(String emergencyNumber) { this.emergencyNumber = emergencyNumber; }

        public String getPoliceNumber() { return policeNumber; }
        public void setPoliceNumber(String policeNumber) { this.policeNumber = policeNumber; }

        public String getFireNumber() { return fireNumber; }
        public void setFireNumber(String fireNumber) { this.fireNumber = fireNumber; }

        public String getAmbulanceNumber() { return ambulanceNumber; }
        public void setAmbulanceNumber(String ambulanceNumber) { this.ambulanceNumber = ambulanceNumber; }

        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }

        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
    }

    /**
     * Data class for emergency statistics
     */
    public static class EmergencyStatistics {
        private int totalAlerts;
        private int activeContacts;
        private int recentAlerts;

        // Getters and setters
        public int getTotalAlerts() { return totalAlerts; }
        public void setTotalAlerts(int totalAlerts) { this.totalAlerts = totalAlerts; }

        public int getActiveContacts() { return activeContacts; }
        public void setActiveContacts(int activeContacts) { this.activeContacts = activeContacts; }

        public int getRecentAlerts() { return recentAlerts; }
        public void setRecentAlerts(int recentAlerts) { this.recentAlerts = recentAlerts; }
    }
}
