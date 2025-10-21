package com.smarthealth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.entity.HealthRecord;
import com.smarthealth.entity.User;
import com.smarthealth.repository.HealthRecordRepository;
import com.smarthealth.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Health Record service for managing user health data
 * 
 * Provides functionality for recording, retrieving, and analyzing health data
 * 
 * @author Smart Health Team
 */
@Service
@Transactional
    private static final Logger log = LoggerFactory.getLogger(HealthRecordService.class);

    // Constructor
    public HealthRecordService(HealthRecordRepository healthRecordRepository, UserRepository userRepository) {
        this.healthRecordRepository = healthRecordRepository;
        this.userRepository = userRepository;
    }
public class HealthRecordService {

    private final HealthRecordRepository healthRecordRepository;
    private final UserRepository userRepository;

    /**
     * Create a new health record
     */
    public HealthRecord createHealthRecord(Long userId, HealthRecord healthRecord) {
        log.info("Creating health record for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        healthRecord.setUser(user);
        healthRecord.setCreatedAt(LocalDateTime.now());
        healthRecord.setUpdatedAt(LocalDateTime.now());

        if (healthRecord.getRecordedAt() == null) {
            healthRecord.setRecordedAt(LocalDateTime.now());
        }

        HealthRecord savedRecord = healthRecordRepository.save(healthRecord);
        log.info("Health record created successfully: {}", savedRecord.getId());

        return savedRecord;
    }

    /**
     * Get health records for a user
     */
    public List<HealthRecord> getHealthRecordsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return healthRecordRepository.findByUser(user);
    }

    /**
     * Get health records for a user with pagination
     */
    public Page<HealthRecord> getHealthRecordsByUser(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return healthRecordRepository.findByUser(user, pageable);
    }

    /**
     * Get health records by type for a user
     */
    public List<HealthRecord> getHealthRecordsByType(Long userId, HealthRecord.RecordType recordType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return healthRecordRepository.findByUserAndRecordType(user, recordType);
    }

    /**
     * Get latest health record by type for a user
     */
    public Optional<HealthRecord> getLatestHealthRecordByType(Long userId, HealthRecord.RecordType recordType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<HealthRecord> records = healthRecordRepository.findLatestByUserAndRecordType(user, recordType);
        return records.isEmpty() ? Optional.empty() : Optional.of(records.get(0));
    }

    /**
     * Get health records within date range
     */
    public List<HealthRecord> getHealthRecordsByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return healthRecordRepository.findByUserAndDateRange(user, startDate, endDate);
    }

    /**
     * Get recent health records
     */
    public List<HealthRecord> getRecentHealthRecords(Long userId, int days) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return healthRecordRepository.findRecentByUser(user, since);
    }

    /**
     * Get abnormal vital signs for a user
     */
    public List<HealthRecord> getAbnormalVitals(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return healthRecordRepository.findAbnormalVitalsByUser(user);
    }

    /**
     * Get high blood pressure records
     */
    public List<HealthRecord> getHighBloodPressureRecords(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return healthRecordRepository.findHighBloodPressureRecords(user);
    }

    /**
     * Get abnormal heart rate records
     */
    public List<HealthRecord> getAbnormalHeartRateRecords(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return healthRecordRepository.findAbnormalHeartRateRecords(user);
    }

    /**
     * Get fever records
     */
    public List<HealthRecord> getFeverRecords(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return healthRecordRepository.findFeverRecords(user);
    }

    /**
     * Record vital signs
     */
    public HealthRecord recordVitalSigns(Long userId, VitalSignsData vitalSignsData) {
        log.info("Recording vital signs for user: {}", userId);

        HealthRecord healthRecord = HealthRecord.builder()
                .recordType(HealthRecord.RecordType.VITAL_SIGNS)
                .systolicPressure(vitalSignsData.getSystolicPressure())
                .diastolicPressure(vitalSignsData.getDiastolicPressure())
                .heartRate(vitalSignsData.getHeartRate())
                .temperature(vitalSignsData.getTemperature())
                .oxygenSaturation(vitalSignsData.getOxygenSaturation())
                .notes(vitalSignsData.getNotes())
                .recordedAt(LocalDateTime.now())
                .build();

        return createHealthRecord(userId, healthRecord);
    }

    /**
     * Record weight and height
     */
    public HealthRecord recordWeightHeight(Long userId, BigDecimal weight, BigDecimal height, String notes) {
        log.info("Recording weight and height for user: {}", userId);

        HealthRecord healthRecord = HealthRecord.builder()
                .recordType(HealthRecord.RecordType.WEIGHT_HEIGHT)
                .weight(weight)
                .height(height)
                .notes(notes)
                .recordedAt(LocalDateTime.now())
                .build();

        return createHealthRecord(userId, healthRecord);
    }

    /**
     * Record blood sugar
     */
    public HealthRecord recordBloodSugar(Long userId, BigDecimal bloodSugar, String notes) {
        log.info("Recording blood sugar for user: {}", userId);

        HealthRecord healthRecord = HealthRecord.builder()
                .recordType(HealthRecord.RecordType.BLOOD_SUGAR)
                .bloodSugar(bloodSugar)
                .notes(notes)
                .recordedAt(LocalDateTime.now())
                .build();

        return createHealthRecord(userId, healthRecord);
    }

    /**
     * Get health statistics for a user
     */
    public HealthStatistics getHealthStatistics(Long userId, int days) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDateTime since = LocalDateTime.now().minusDays(days);
        
        // Get recent vital signs
        List<HealthRecord> recentVitals = healthRecordRepository.findRecentByUser(user, since).stream()
                .filter(record -> record.getRecordType() == HealthRecord.RecordType.VITAL_SIGNS)
                .toList();

        HealthStatistics stats = new HealthStatistics();

        if (!recentVitals.isEmpty()) {
            // Calculate averages
            double avgSystolic = recentVitals.stream()
                    .filter(r -> r.getSystolicPressure() != null)
                    .mapToDouble(r -> r.getSystolicPressure().doubleValue())
                    .average()
                    .orElse(0.0);

            double avgDiastolic = recentVitals.stream()
                    .filter(r -> r.getDiastolicPressure() != null)
                    .mapToDouble(r -> r.getDiastolicPressure().doubleValue())
                    .average()
                    .orElse(0.0);

            double avgHeartRate = recentVitals.stream()
                    .filter(r -> r.getHeartRate() != null)
                    .mapToDouble(HealthRecord::getHeartRate)
                    .average()
                    .orElse(0.0);

            double avgTemperature = recentVitals.stream()
                    .filter(r -> r.getTemperature() != null)
                    .mapToDouble(r -> r.getTemperature().doubleValue())
                    .average()
                    .orElse(0.0);

            stats.setAverageSystolicPressure(BigDecimal.valueOf(avgSystolic));
            stats.setAverageDiastolicPressure(BigDecimal.valueOf(avgDiastolic));
            stats.setAverageHeartRate((int) Math.round(avgHeartRate));
            stats.setAverageTemperature(BigDecimal.valueOf(avgTemperature));
        }

        // Count abnormal readings
        stats.setAbnormalVitalsCount(healthRecordRepository.findAbnormalVitalsByUser(user).size());
        stats.setHighBloodPressureCount(healthRecordRepository.findHighBloodPressureRecords(user).size());
        stats.setAbnormalHeartRateCount(healthRecordRepository.findAbnormalHeartRateRecords(user).size());
        stats.setFeverCount(healthRecordRepository.findFeverRecords(user).size());

        return stats;
    }

    /**
     * Update health record
     */
    public HealthRecord updateHealthRecord(Long recordId, HealthRecord updatedRecord) {
        log.info("Updating health record: {}", recordId);

        HealthRecord existingRecord = healthRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Health record not found"));

        // Update allowed fields
        if (updatedRecord.getNotes() != null) {
            existingRecord.setNotes(updatedRecord.getNotes());
        }
        if (updatedRecord.getRecordedAt() != null) {
            existingRecord.setRecordedAt(updatedRecord.getRecordedAt());
        }

        existingRecord.setUpdatedAt(LocalDateTime.now());

        return healthRecordRepository.save(existingRecord);
    }

    /**
     * Delete health record
     */
    public void deleteHealthRecord(Long recordId) {
        log.info("Deleting health record: {}", recordId);

        if (!healthRecordRepository.existsById(recordId)) {
            throw new RuntimeException("Health record not found");
        }

        healthRecordRepository.deleteById(recordId);
        log.info("Health record deleted: {}", recordId);
    }

    /**
     * Data class for vital signs input
     */
    public static class VitalSignsData {
        private BigDecimal systolicPressure;
        private BigDecimal diastolicPressure;
        private Integer heartRate;
        private BigDecimal temperature;
        private BigDecimal oxygenSaturation;
        private String notes;

        // Getters and setters
        public BigDecimal getSystolicPressure() { return systolicPressure; }
        public void setSystolicPressure(BigDecimal systolicPressure) { this.systolicPressure = systolicPressure; }

        public BigDecimal getDiastolicPressure() { return diastolicPressure; }
        public void setDiastolicPressure(BigDecimal diastolicPressure) { this.diastolicPressure = diastolicPressure; }

        public Integer getHeartRate() { return heartRate; }
        public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }

        public BigDecimal getTemperature() { return temperature; }
        public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }

        public BigDecimal getOxygenSaturation() { return oxygenSaturation; }
        public void setOxygenSaturation(BigDecimal oxygenSaturation) { this.oxygenSaturation = oxygenSaturation; }

        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    /**
     * Data class for health statistics
     */
    public static class HealthStatistics {
        private BigDecimal averageSystolicPressure;
        private BigDecimal averageDiastolicPressure;
        private Integer averageHeartRate;
        private BigDecimal averageTemperature;
        private int abnormalVitalsCount;
        private int highBloodPressureCount;
        private int abnormalHeartRateCount;
        private int feverCount;

        // Getters and setters
        public BigDecimal getAverageSystolicPressure() { return averageSystolicPressure; }
        public void setAverageSystolicPressure(BigDecimal averageSystolicPressure) { this.averageSystolicPressure = averageSystolicPressure; }

        public BigDecimal getAverageDiastolicPressure() { return averageDiastolicPressure; }
        public void setAverageDiastolicPressure(BigDecimal averageDiastolicPressure) { this.averageDiastolicPressure = averageDiastolicPressure; }

        public Integer getAverageHeartRate() { return averageHeartRate; }
        public void setAverageHeartRate(Integer averageHeartRate) { this.averageHeartRate = averageHeartRate; }

        public BigDecimal getAverageTemperature() { return averageTemperature; }
        public void setAverageTemperature(BigDecimal averageTemperature) { this.averageTemperature = averageTemperature; }

        public int getAbnormalVitalsCount() { return abnormalVitalsCount; }
        public void setAbnormalVitalsCount(int abnormalVitalsCount) { this.abnormalVitalsCount = abnormalVitalsCount; }

        public int getHighBloodPressureCount() { return highBloodPressureCount; }
        public void setHighBloodPressureCount(int highBloodPressureCount) { this.highBloodPressureCount = highBloodPressureCount; }

        public int getAbnormalHeartRateCount() { return abnormalHeartRateCount; }
        public void setAbnormalHeartRateCount(int abnormalHeartRateCount) { this.abnormalHeartRateCount = abnormalHeartRateCount; }

        public int getFeverCount() { return feverCount; }
        public void setFeverCount(int feverCount) { this.feverCount = feverCount; }
    }
}
