package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Notification controller for managing notifications and reminders
 * 
 * @author Smart Health Team
 */

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*", maxAge = 3600)
    @PostMapping("/medication-reminder")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestBody MedicationReminderRequest request,
    @PostMapping("/health-alert")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestBody HealthAlertRequest request,
    @PostMapping("/appointment-reminder")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestBody AppointmentReminderRequest request,
    @PostMapping("/health-tip")
    @PreAuthorize("hasRole('ADMIN')")
            @RequestBody HealthTipRequest request,
    @GetMapping("/history")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class NotificationController {

    private final NotificationService notificationService;
    private final String medicationName;
    private final LocalDateTime reminderTime;
    private final String alertType;
    private final String message;
    private final String doctorName;
    private final LocalDateTime appointmentTime;
    private final String tip;
    private final String message;
    private final String message;

    // Constructor
    public NotificationController(NotificationService notificationService, String medicationName, LocalDateTime reminderTime, String alertType, String message, String doctorName, LocalDateTime appointmentTime, String tip, String message, String message) {
        this.notificationService = notificationService;
        this.medicationName = medicationName;
        this.reminderTime = reminderTime;
        this.alertType = alertType;
        this.message = message;
        this.doctorName = doctorName;
        this.appointmentTime = appointmentTime;
        this.tip = tip;
        this.message = message;
        this.message = message;
    }

    private final NotificationService notificationService;

        /**
         * Send medication reminder
         */
        @PostMapping("/medication-reminder")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> sendMedicationReminder(
                @RequestBody MedicationReminderRequest request,
                Authentication authentication) {
            try {
                // In a real implementation, get user from authentication
                notificationService.sendMedicationReminder(
                    null, // Would be: getCurrentUser(authentication)
                    request.getMedicationName(),
                    request.getReminderTime()
                );

                return ResponseEntity.ok(new MessageResponse("Medication reminder sent successfully"));

            } catch (Exception e) {
                log.error("Error sending medication reminder", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to send medication reminder: " + e.getMessage()));
            }
        }

        /**
         * Send health alert
         */
        @PostMapping("/health-alert")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> sendHealthAlert(
                @RequestBody HealthAlertRequest request,
                Authentication authentication) {
            try {
                notificationService.sendHealthAlert(
                    null, // Would be: getCurrentUser(authentication)
                    request.getAlertType(),
                    request.getMessage()
                );

                return ResponseEntity.ok(new MessageResponse("Health alert sent successfully"));

            } catch (Exception e) {
                log.error("Error sending health alert", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to send health alert: " + e.getMessage()));
            }
        }

        /**
         * Send appointment reminder
         */
        @PostMapping("/appointment-reminder")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> sendAppointmentReminder(
                @RequestBody AppointmentReminderRequest request,
                Authentication authentication) {
            try {
                notificationService.sendAppointmentReminder(
                    null, // Would be: getCurrentUser(authentication)
                    request.getDoctorName(),
                    request.getAppointmentTime()
                );

                return ResponseEntity.ok(new MessageResponse("Appointment reminder sent successfully"));

            } catch (Exception e) {
                log.error("Error sending appointment reminder", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to send appointment reminder: " + e.getMessage()));
            }
        }

        /**
         * Send health tip
         */
        @PostMapping("/health-tip")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<?> sendHealthTip(
                @RequestBody HealthTipRequest request,
                Authentication authentication) {
            try {
                notificationService.sendHealthTip(
                    null, // Would be: getCurrentUser(authentication)
                    request.getTip()
                );

                return ResponseEntity.ok(new MessageResponse("Health tip sent successfully"));

            } catch (Exception e) {
                log.error("Error sending health tip", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to send health tip: " + e.getMessage()));
            }
        }

        /**
         * Get notification history
         */
        @GetMapping("/history")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getNotificationHistory(Authentication authentication) {
            try {
                List<NotificationService.NotificationLog> history = notificationService.getNotificationHistory(
                    null // Would be: getCurrentUser(authentication)
                );

                return ResponseEntity.ok(history);

            } catch (Exception e) {
                log.error("Error getting notification history", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get notification history: " + e.getMessage()));
            }
        }

        // Request DTOs
        public static class MedicationReminderRequest {
            private String medicationName;
            private LocalDateTime reminderTime;

            public String getMedicationName() { return medicationName; }
            public void setMedicationName(String medicationName) { this.medicationName = medicationName; }

            public LocalDateTime getReminderTime() { return reminderTime; }
            public void setReminderTime(LocalDateTime reminderTime) { this.reminderTime = reminderTime; }
        }

        public static class HealthAlertRequest {
            private String alertType;
            private String message;

            public String getAlertType() { return alertType; }
            public void setAlertType(String alertType) { this.alertType = alertType; }

            public String getMessage() { return message; }
            public void setMessage(String message) { this.message = message; }
        }

        public static class AppointmentReminderRequest {
            private String doctorName;
            private LocalDateTime appointmentTime;

            public String getDoctorName() { return doctorName; }
            public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

            public LocalDateTime getAppointmentTime() { return appointmentTime; }
            public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }
        }

        public static class HealthTipRequest {
            private String tip;

            public String getTip() { return tip; }
            public void setTip(String tip) { this.tip = tip; }
        }

        public static class MessageResponse {
            private String message;

            public MessageResponse(String message) {
                this.message = message;
            }

            public String getMessage() { return message; }
            public void setMessage(String message) { this.message = message; }
        }

        public static class ErrorResponse {
            private String message;

            public ErrorResponse(String message) {
                this.message = message;
            }

            public String getMessage() { return message; }
            public void setMessage(String message) { this.message = message; }
        }
}