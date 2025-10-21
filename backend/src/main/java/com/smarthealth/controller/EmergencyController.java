package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.entity.EmergencyAlert;
import com.smarthealth.entity.EmergencyContact;
import com.smarthealth.entity.User;
import com.smarthealth.service.EmergencyService;
import com.smarthealth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Emergency controller for handling emergency situations
 * 
 * Provides endpoints for SOS alerts, emergency contacts, and emergency services
 * 
 * @author Smart Health Team
 */

@RestController
@RequestMapping("/api/emergency")
@CrossOrigin(origins = "*", maxAge = 3600)
    @PostMapping("/sos")
    @GetMapping("/contacts")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PostMapping("/contacts")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PutMapping("/contacts/{contactId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
                                                  @Valid @RequestBody EmergencyContactRequest request,
    @DeleteMapping("/contacts/{contactId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/alerts")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/alerts/{alertId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PutMapping("/alerts/{alertId}/status")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
                                                       @RequestParam EmergencyAlert.AlertStatus status,
    @GetMapping("/services")
                                                @RequestParam(required = false) Double longitude) {
    @PostMapping("/test-notification")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class EmergencyController {

    private final EmergencyService emergencyService;
    private final UserService userService;
    private final Double latitude;
    private final Double longitude;
    private final String message;
    private final String name;
    private final String phoneNumber;
    private final String email;
    private final String address;
    private final Boolean smsEnabled;
    private final Boolean emailEnabled;
    private final Boolean callEnabled;
    private final String notes;
    private final Long alertId;
    private final String message;
    private final String status;
    private final String message;
    private final String message;

    // Constructor
    public EmergencyController(EmergencyService emergencyService, UserService userService, Double latitude, Double longitude, String message, String name, String phoneNumber, String email, String address, Boolean smsEnabled, Boolean emailEnabled, Boolean callEnabled, String notes, Long alertId, String message, String status, String message, String message) {
        this.emergencyService = emergencyService;
        this.userService = userService;
        this.latitude = latitude;
        this.longitude = longitude;
        this.message = message;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.smsEnabled = smsEnabled;
        this.emailEnabled = emailEnabled;
        this.callEnabled = callEnabled;
        this.notes = notes;
        this.alertId = alertId;
        this.message = message;
        this.status = status;
        this.message = message;
        this.message = message;
    }

    private final EmergencyService emergencyService;
        private final UserService userService;

        /**
         * Trigger SOS emergency alert
         */
        @PostMapping("/sos")
        public ResponseEntity<?> triggerSOS(@Valid @RequestBody SOSRequest request,
                                          Authentication authentication) {
            try {
                User currentUser = null;

                // If user is authenticated, get their info
                if (authentication != null && authentication.isAuthenticated()) {
                    UserService.UserPrincipal userPrincipal = (UserService.UserPrincipal) authentication.getPrincipal();
                    currentUser = userService.getUserById(userPrincipal.getId());
                }

                EmergencyAlert alert = emergencyService.triggerSOSAlert(
                    currentUser,
                    request.getLatitude(),
                    request.getLongitude(),
                    request.getMessage()
                );

                log.info("SOS alert triggered: {}", alert.getId());

                return ResponseEntity.ok(new SOSResponse(
                    alert.getId(),
                    "SOS alert sent successfully",
                    alert.getStatus().name()
                ));

            } catch (Exception e) {
                log.error("Failed to trigger SOS alert", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to trigger SOS alert: " + e.getMessage()));
            }
        }

        /**
         * Get emergency contacts for current user
         */
        @GetMapping("/contacts")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getEmergencyContacts(Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                var contacts = emergencyService.getEmergencyContacts(currentUser.getId());

                return ResponseEntity.ok(contacts);

            } catch (Exception e) {
                log.error("Failed to get emergency contacts", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get emergency contacts: " + e.getMessage()));
            }
        }

        /**
         * Add emergency contact
         */
        @PostMapping("/contacts")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> addEmergencyContact(@Valid @RequestBody EmergencyContactRequest request,
                                                   Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                var contact = emergencyService.addEmergencyContact(
                    currentUser.getId(),
                    request.getName(),
                    request.getPhoneNumber(),
                    request.getEmail(),
                    request.getAddress(),
                    request.getRelationship(),
                    request.getPriority(),
                    request.getSmsEnabled(),
                    request.getEmailEnabled(),
                    request.getCallEnabled(),
                    request.getNotes()
                );

                log.info("Emergency contact added for user: {}", currentUser.getUsername());

                return ResponseEntity.ok(contact);

            } catch (Exception e) {
                log.error("Failed to add emergency contact", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to add emergency contact: " + e.getMessage()));
            }
        }

        /**
         * Update emergency contact
         */
        @PutMapping("/contacts/{contactId}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> updateEmergencyContact(@PathVariable Long contactId,
                                                      @Valid @RequestBody EmergencyContactRequest request,
                                                      Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                var contact = emergencyService.updateEmergencyContact(
                    contactId,
                    request.getName(),
                    request.getPhoneNumber(),
                    request.getEmail(),
                    request.getAddress(),
                    request.getRelationship(),
                    request.getPriority(),
                    request.getSmsEnabled(),
                    request.getEmailEnabled(),
                    request.getCallEnabled(),
                    request.getNotes()
                );

                log.info("Emergency contact updated: {}", contactId);

                return ResponseEntity.ok(contact);

            } catch (Exception e) {
                log.error("Failed to update emergency contact", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to update emergency contact: " + e.getMessage()));
            }
        }

        /**
         * Delete emergency contact
         */
        @DeleteMapping("/contacts/{contactId}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> deleteEmergencyContact(@PathVariable Long contactId,
                                                      Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                emergencyService.deleteEmergencyContact(contactId);

                log.info("Emergency contact deleted: {}", contactId);

                return ResponseEntity.ok(new SuccessResponse("Emergency contact deleted successfully"));

            } catch (Exception e) {
                log.error("Failed to delete emergency contact", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to delete emergency contact: " + e.getMessage()));
            }
        }

        /**
         * Get emergency alerts for current user
         */
        @GetMapping("/alerts")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getEmergencyAlerts(Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                var alerts = emergencyService.getEmergencyAlerts(currentUser.getId());

                return ResponseEntity.ok(alerts);

            } catch (Exception e) {
                log.error("Failed to get emergency alerts", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get emergency alerts: " + e.getMessage()));
            }
        }

        /**
         * Get emergency alert by ID
         */
        @GetMapping("/alerts/{alertId}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getEmergencyAlert(@PathVariable Long alertId,
                                                 Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                var alert = emergencyService.getEmergencyAlert(alertId);

                return ResponseEntity.ok(alert);

            } catch (Exception e) {
                log.error("Failed to get emergency alert", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get emergency alert: " + e.getMessage()));
            }
        }

        /**
         * Update emergency alert status
         */
        @PutMapping("/alerts/{alertId}/status")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> updateEmergencyAlertStatus(@PathVariable Long alertId,
                                                           @RequestParam EmergencyAlert.AlertStatus status,
                                                           Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                var alert = emergencyService.updateAlertStatus(alertId, status);

                log.info("Emergency alert status updated: {}", alertId);

                return ResponseEntity.ok(alert);

            } catch (Exception e) {
                log.error("Failed to update emergency alert status", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to update emergency alert status: " + e.getMessage()));
            }
        }

        /**
         * Get emergency services information
         */
        @GetMapping("/services")
        public ResponseEntity<?> getEmergencyServices(@RequestParam(required = false) Double latitude,
                                                    @RequestParam(required = false) Double longitude) {
            try {
                var services = emergencyService.getEmergencyServices(latitude, longitude);

                return ResponseEntity.ok(services);

            } catch (Exception e) {
                log.error("Failed to get emergency services", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get emergency services: " + e.getMessage()));
            }
        }

        /**
         * Test emergency notification system
         */
        @PostMapping("/test-notification")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> testEmergencyNotification(@RequestParam String phoneNumber,
                                                         Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                boolean success = emergencyService.testEmergencyNotification(currentUser.getId(), phoneNumber);

                if (success) {
                    return ResponseEntity.ok(new SuccessResponse("Test notification sent successfully"));
                } else {
                    return ResponseEntity.badRequest()
                            .body(new ErrorResponse("Failed to send test notification"));
                }

            } catch (Exception e) {
                log.error("Failed to send test notification", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to send test notification: " + e.getMessage()));
            }
        }

        /**
         * Get emergency statistics
         */
        @GetMapping("/statistics")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getEmergencyStatistics(Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                var statistics = emergencyService.getEmergencyStatistics(currentUser.getId());

                return ResponseEntity.ok(statistics);

            } catch (Exception e) {
                log.error("Failed to get emergency statistics", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get emergency statistics: " + e.getMessage()));
            }
        }

        /**
         * Get current user from authentication
         */
        private User getCurrentUser(Authentication authentication) {
            UserService.UserPrincipal userPrincipal = (UserService.UserPrincipal) authentication.getPrincipal();
            return userService.getUserById(userPrincipal.getId());
        }

        // Request DTOs
        public static class SOSRequest {
            private Double latitude;
            private Double longitude;
            private String message;

            // Getters and setters
            public Double getLatitude() { return latitude; }
            public void setLatitude(Double latitude) { this.latitude = latitude; }

            public Double getLongitude() { return longitude; }
            public void setLongitude(Double longitude) { this.longitude = longitude; }

            public String getMessage() { return message; }
            public void setMessage(String message) { this.message = message; }
        }

        public static class EmergencyContactRequest {
            private String name;
            private String phoneNumber;
            private String email;
            private String address;
            private EmergencyContact.RelationshipType relationship;
            private EmergencyContact.ContactPriority priority;
            private Boolean smsEnabled;
            private Boolean emailEnabled;
            private Boolean callEnabled;
            private String notes;

            // Getters and setters
            public String getName() { return name; }
            public void setName(String name) { this.name = name; }

            public String getPhoneNumber() { return phoneNumber; }
            public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

            public String getEmail() { return email; }
            public void setEmail(String email) { this.email = email; }

            public String getAddress() { return address; }
            public void setAddress(String address) { this.address = address; }

            public EmergencyContact.RelationshipType getRelationship() { return relationship; }
            public void setRelationship(EmergencyContact.RelationshipType relationship) { this.relationship = relationship; }

            public EmergencyContact.ContactPriority getPriority() { return priority; }
            public void setPriority(EmergencyContact.ContactPriority priority) { this.priority = priority; }

            public Boolean getSmsEnabled() { return smsEnabled; }
            public void setSmsEnabled(Boolean smsEnabled) { this.smsEnabled = smsEnabled; }

            public Boolean getEmailEnabled() { return emailEnabled; }
            public void setEmailEnabled(Boolean emailEnabled) { this.emailEnabled = emailEnabled; }

            public Boolean getCallEnabled() { return callEnabled; }
            public void setCallEnabled(Boolean callEnabled) { this.callEnabled = callEnabled; }

            public String getNotes() { return notes; }
            public void setNotes(String notes) { this.notes = notes; }
        }

        // Response DTOs
        public static class SOSResponse {
            private Long alertId;
            private String message;
            private String status;

            public SOSResponse(Long alertId, String message, String status) {
                this.alertId = alertId;
                this.message = message;
                this.status = status;
            }

            // Getters and setters
            public Long getAlertId() { return alertId; }
            public void setAlertId(Long alertId) { this.alertId = alertId; }

            public String getMessage() { return message; }
            public void setMessage(String message) { this.message = message; }

            public String getStatus() { return status; }
            public void setStatus(String status) { this.status = status; }
        }

        public static class ErrorResponse {
            private String message;

            public ErrorResponse(String message) {
                this.message = message;
            }

            public String getMessage() {
                return message;
            }

            public void setMessage(String message) {
                this.message = message;
            }
        }

        public static class SuccessResponse {
            private String message;

            public SuccessResponse(String message) {
                this.message = message;
            }

            public String getMessage() {
                return message;
            }

            public void setMessage(String message) {
                this.message = message;
            }
        }
}