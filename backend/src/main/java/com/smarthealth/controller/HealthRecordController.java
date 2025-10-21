package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.dto.request.HealthRecordRequest;
import com.smarthealth.dto.request.VitalSignsRequest;
import com.smarthealth.entity.HealthRecord;
import com.smarthealth.entity.User;
import com.smarthealth.service.HealthRecordService;
import com.smarthealth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Health Record controller for managing user health data
 * 
 * Provides endpoints for recording, retrieving, and analyzing health data
 * 
 * @author Smart Health Team
 */

@RestController
@RequestMapping("/api/health-records")
@CrossOrigin(origins = "*", maxAge = 3600)
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PostMapping("/vital-signs")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PostMapping("/weight-height")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
                                              @RequestParam BigDecimal height,
                                              @RequestParam(required = false) String notes,
    @PostMapping("/blood-sugar")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
                                            @RequestParam(required = false) String notes,
    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/type/{recordType}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/latest/{recordType}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/date-range")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
    @GetMapping("/recent")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/abnormal-vitals")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/high-blood-pressure")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @PutMapping("/{recordId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
                                              @Valid @RequestBody HealthRecordRequest request,
    @DeleteMapping("/{recordId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class HealthRecordController {

    private final HealthRecordService healthRecordService;
    private final UserService userService;
    private final String message;
    private final String message;

    // Constructor
    public HealthRecordController(HealthRecordService healthRecordService, UserService userService, String message, String message) {
        this.healthRecordService = healthRecordService;
        this.userService = userService;
        this.message = message;
        this.message = message;
    }

    private final HealthRecordService healthRecordService;
        private final UserService userService;

        /**
         * Create a new health record
         */
        @PostMapping
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> createHealthRecord(@Valid @RequestBody HealthRecordRequest request,
                                                  Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                HealthRecord healthRecord = HealthRecord.builder()
                        .recordType(request.getRecordType())
                        .systolicPressure(request.getSystolicPressure())
                        .diastolicPressure(request.getDiastolicPressure())
                        .heartRate(request.getHeartRate())
                        .temperature(request.getTemperature())
                        .weight(request.getWeight())
                        .height(request.getHeight())
                        .bloodSugar(request.getBloodSugar())
                        .oxygenSaturation(request.getOxygenSaturation())
                        .notes(request.getNotes())
                        .recordedAt(request.getRecordedAt() != null ? request.getRecordedAt() : LocalDateTime.now())
                        .build();

                HealthRecord savedRecord = healthRecordService.createHealthRecord(currentUser.getId(), healthRecord);

                log.info("Health record created for user: {}", currentUser.getUsername());

                return ResponseEntity.ok(savedRecord);

            } catch (Exception e) {
                log.error("Failed to create health record", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to create health record: " + e.getMessage()));
            }
        }

        /**
         * Record vital signs
         */
        @PostMapping("/vital-signs")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> recordVitalSigns(@Valid @RequestBody VitalSignsRequest request,
                                                Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                HealthRecordService.VitalSignsData vitalSignsData = new HealthRecordService.VitalSignsData();
                vitalSignsData.setSystolicPressure(request.getSystolicPressure());
                vitalSignsData.setDiastolicPressure(request.getDiastolicPressure());
                vitalSignsData.setHeartRate(request.getHeartRate());
                vitalSignsData.setTemperature(request.getTemperature());
                vitalSignsData.setOxygenSaturation(request.getOxygenSaturation());
                vitalSignsData.setNotes(request.getNotes());

                HealthRecord savedRecord = healthRecordService.recordVitalSigns(currentUser.getId(), vitalSignsData);

                log.info("Vital signs recorded for user: {}", currentUser.getUsername());

                return ResponseEntity.ok(savedRecord);

            } catch (Exception e) {
                log.error("Failed to record vital signs", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to record vital signs: " + e.getMessage()));
            }
        }

        /**
         * Record weight and height
         */
        @PostMapping("/weight-height")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> recordWeightHeight(@RequestParam BigDecimal weight,
                                                  @RequestParam BigDecimal height,
                                                  @RequestParam(required = false) String notes,
                                                  Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                HealthRecord savedRecord = healthRecordService.recordWeightHeight(
                    currentUser.getId(), weight, height, notes);

                log.info("Weight and height recorded for user: {}", currentUser.getUsername());

                return ResponseEntity.ok(savedRecord);

            } catch (Exception e) {
                log.error("Failed to record weight and height", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to record weight and height: " + e.getMessage()));
            }
        }

        /**
         * Record blood sugar
         */
        @PostMapping("/blood-sugar")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> recordBloodSugar(@RequestParam BigDecimal bloodSugar,
                                                @RequestParam(required = false) String notes,
                                                Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                HealthRecord savedRecord = healthRecordService.recordBloodSugar(
                    currentUser.getId(), bloodSugar, notes);

                log.info("Blood sugar recorded for user: {}", currentUser.getUsername());

                return ResponseEntity.ok(savedRecord);

            } catch (Exception e) {
                log.error("Failed to record blood sugar", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to record blood sugar: " + e.getMessage()));
            }
        }

        /**
         * Get health records for current user
         */
        @GetMapping
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getHealthRecords(Pageable pageable,
                                                Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                Page<HealthRecord> records = healthRecordService.getHealthRecordsByUser(
                    currentUser.getId(), pageable);

                return ResponseEntity.ok(records);

            } catch (Exception e) {
                log.error("Failed to get health records", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get health records: " + e.getMessage()));
            }
        }

        /**
         * Get health records by type
         */
        @GetMapping("/type/{recordType}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getHealthRecordsByType(@PathVariable HealthRecord.RecordType recordType,
                                                      Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                List<HealthRecord> records = healthRecordService.getHealthRecordsByType(
                    currentUser.getId(), recordType);

                return ResponseEntity.ok(records);

            } catch (Exception e) {
                log.error("Failed to get health records by type", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get health records: " + e.getMessage()));
            }
        }

        /**
         * Get latest health record by type
         */
        @GetMapping("/latest/{recordType}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getLatestHealthRecordByType(@PathVariable HealthRecord.RecordType recordType,
                                                           Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                var record = healthRecordService.getLatestHealthRecordByType(
                    currentUser.getId(), recordType);

                return ResponseEntity.ok(record.orElse(null));

            } catch (Exception e) {
                log.error("Failed to get latest health record", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get latest health record: " + e.getMessage()));
            }
        }

        /**
         * Get health records within date range
         */
        @GetMapping("/date-range")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getHealthRecordsByDateRange(
                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                List<HealthRecord> records = healthRecordService.getHealthRecordsByDateRange(
                    currentUser.getId(), startDate, endDate);

                return ResponseEntity.ok(records);

            } catch (Exception e) {
                log.error("Failed to get health records by date range", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get health records: " + e.getMessage()));
            }
        }

        /**
         * Get recent health records
         */
        @GetMapping("/recent")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getRecentHealthRecords(@RequestParam(defaultValue = "30") int days,
                                                      Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                List<HealthRecord> records = healthRecordService.getRecentHealthRecords(
                    currentUser.getId(), days);

                return ResponseEntity.ok(records);

            } catch (Exception e) {
                log.error("Failed to get recent health records", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get recent health records: " + e.getMessage()));
            }
        }

        /**
         * Get abnormal vital signs
         */
        @GetMapping("/abnormal-vitals")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getAbnormalVitals(Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                List<HealthRecord> records = healthRecordService.getAbnormalVitals(currentUser.getId());

                return ResponseEntity.ok(records);

            } catch (Exception e) {
                log.error("Failed to get abnormal vitals", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get abnormal vitals: " + e.getMessage()));
            }
        }

        /**
         * Get high blood pressure records
         */
        @GetMapping("/high-blood-pressure")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getHighBloodPressureRecords(Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                List<HealthRecord> records = healthRecordService.getHighBloodPressureRecords(
                    currentUser.getId());

                return ResponseEntity.ok(records);

            } catch (Exception e) {
                log.error("Failed to get high blood pressure records", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get high blood pressure records: " + e.getMessage()));
            }
        }

        /**
         * Get health statistics
         */
        @GetMapping("/statistics")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getHealthStatistics(@RequestParam(defaultValue = "30") int days,
                                                   Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                HealthRecordService.HealthStatistics stats = healthRecordService.getHealthStatistics(
                    currentUser.getId(), days);

                return ResponseEntity.ok(stats);

            } catch (Exception e) {
                log.error("Failed to get health statistics", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get health statistics: " + e.getMessage()));
            }
        }

        /**
         * Update health record
         */
        @PutMapping("/{recordId}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> updateHealthRecord(@PathVariable Long recordId,
                                                  @Valid @RequestBody HealthRecordRequest request,
                                                  Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                HealthRecord updatedRecord = HealthRecord.builder()
                        .notes(request.getNotes())
                        .recordedAt(request.getRecordedAt())
                        .build();

                HealthRecord savedRecord = healthRecordService.updateHealthRecord(recordId, updatedRecord);

                log.info("Health record updated: {}", recordId);

                return ResponseEntity.ok(savedRecord);

            } catch (Exception e) {
                log.error("Failed to update health record", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to update health record: " + e.getMessage()));
            }
        }

        /**
         * Delete health record
         */
        @DeleteMapping("/{recordId}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> deleteHealthRecord(@PathVariable Long recordId,
                                                  Authentication authentication) {
            try {
                User currentUser = getCurrentUser(authentication);

                healthRecordService.deleteHealthRecord(recordId);

                log.info("Health record deleted: {}", recordId);

                return ResponseEntity.ok(new SuccessResponse("Health record deleted successfully"));

            } catch (Exception e) {
                log.error("Failed to delete health record", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to delete health record: " + e.getMessage()));
            }
        }

        /**
         * Get current user from authentication
         */
        private User getCurrentUser(Authentication authentication) {
            UserService.UserPrincipal userPrincipal = (UserService.UserPrincipal) authentication.getPrincipal();
            return userService.getUserById(userPrincipal.getId());
        }

        // Response DTOs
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