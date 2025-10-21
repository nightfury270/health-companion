package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.entity.Medication;
import com.smarthealth.service.MedicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Medication controller for managing medications and reminders
 * 
 * @author Smart Health Team
 */

@RestController
@RequestMapping("/api/medications")
@CrossOrigin(origins = "*", maxAge = 3600)
    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestBody MedicationRequest request,
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @PathVariable Long id,
            @RequestBody MedicationRequest request,
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/reminders")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PostMapping("/{id}/taken")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class MedicationController {

    private final MedicationService medicationService;
    private final String name;
    private final String dosage;
    private final String frequency;
    private final String instructions;
    private final String startDate;
    private final String endDate;
    private final Boolean hasReminders;
    private final String message;
    private final String message;

    // Constructor
    public MedicationController(MedicationService medicationService, String name, String dosage, String frequency, String instructions, String startDate, String endDate, Boolean hasReminders, String message, String message) {
        this.medicationService = medicationService;
        this.name = name;
        this.dosage = dosage;
        this.frequency = frequency;
        this.instructions = instructions;
        this.startDate = startDate;
        this.endDate = endDate;
        this.hasReminders = hasReminders;
        this.message = message;
        this.message = message;
    }

    private final MedicationService medicationService;

        /**
         * Get all medications for current user
         */
        @GetMapping
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getAllMedications(Authentication authentication) {
            try {
                List<Medication> medications = medicationService.getAllMedications(null); // Would be: getCurrentUser(authentication)
                return ResponseEntity.ok(medications);

            } catch (Exception e) {
                log.error("Error getting medications", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get medications: " + e.getMessage()));
            }
        }

        /**
         * Add new medication
         */
        @PostMapping
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> addMedication(
                @RequestBody MedicationRequest request,
                Authentication authentication) {
            try {
                Medication medication = medicationService.addMedication(null, request); // Would be: getCurrentUser(authentication)
                return ResponseEntity.ok(medication);

            } catch (Exception e) {
                log.error("Error adding medication", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to add medication: " + e.getMessage()));
            }
        }

        /**
         * Update medication
         */
        @PutMapping("/{id}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> updateMedication(
                @PathVariable Long id,
                @RequestBody MedicationRequest request,
                Authentication authentication) {
            try {
                Medication medication = medicationService.updateMedication(id, request);
                return ResponseEntity.ok(medication);

            } catch (Exception e) {
                log.error("Error updating medication", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to update medication: " + e.getMessage()));
            }
        }

        /**
         * Delete medication
         */
        @DeleteMapping("/{id}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> deleteMedication(@PathVariable Long id, Authentication authentication) {
            try {
                medicationService.deleteMedication(id);
                return ResponseEntity.ok(new MessageResponse("Medication deleted successfully"));

            } catch (Exception e) {
                log.error("Error deleting medication", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to delete medication: " + e.getMessage()));
            }
        }

        /**
         * Get medication by ID
         */
        @GetMapping("/{id}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getMedication(@PathVariable Long id, Authentication authentication) {
            try {
                Medication medication = medicationService.getMedicationById(id);
                if (medication != null) {
                    return ResponseEntity.ok(medication);
                } else {
                    return ResponseEntity.notFound().build();
                }

            } catch (Exception e) {
                log.error("Error getting medication", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get medication: " + e.getMessage()));
            }
        }

        /**
         * Get upcoming medication reminders
         */
        @GetMapping("/reminders")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getUpcomingReminders(Authentication authentication) {
            try {
                List<Medication> reminders = medicationService.getUpcomingReminders(null); // Would be: getCurrentUser(authentication)
                return ResponseEntity.ok(reminders);

            } catch (Exception e) {
                log.error("Error getting medication reminders", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get reminders: " + e.getMessage()));
            }
        }

        /**
         * Mark medication as taken
         */
        @PostMapping("/{id}/taken")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> markMedicationTaken(@PathVariable Long id, Authentication authentication) {
            try {
                medicationService.markMedicationTaken(id);
                return ResponseEntity.ok(new MessageResponse("Medication marked as taken"));

            } catch (Exception e) {
                log.error("Error marking medication as taken", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to mark medication as taken: " + e.getMessage()));
            }
        }

        /**
         * Get medication statistics
         */
        @GetMapping("/statistics")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getMedicationStatistics(Authentication authentication) {
            try {
                MedicationService.MedicationStatistics stats = medicationService.getMedicationStatistics(null); // Would be: getCurrentUser(authentication)
                return ResponseEntity.ok(stats);

            } catch (Exception e) {
                log.error("Error getting medication statistics", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get statistics: " + e.getMessage()));
            }
        }

        // Request DTO
        public static class MedicationRequest {
            private String name;
            private String dosage;
            private String frequency;
            private String instructions;
            private String startDate;
            private String endDate;
            private Boolean hasReminders;

            // Getters and setters
            public String getName() { return name; }
            public void setName(String name) { this.name = name; }

            public String getDosage() { return dosage; }
            public void setDosage(String dosage) { this.dosage = dosage; }

            public String getFrequency() { return frequency; }
            public void setFrequency(String frequency) { this.frequency = frequency; }

            public String getInstructions() { return instructions; }
            public void setInstructions(String instructions) { this.instructions = instructions; }

            public String getStartDate() { return startDate; }
            public void setStartDate(String startDate) { this.startDate = startDate; }

            public String getEndDate() { return endDate; }
            public void setEndDate(String endDate) { this.endDate = endDate; }

            public Boolean getHasReminders() { return hasReminders; }
            public void setHasReminders(Boolean hasReminders) { this.hasReminders = hasReminders; }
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