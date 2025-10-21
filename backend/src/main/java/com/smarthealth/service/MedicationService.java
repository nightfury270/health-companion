package com.smarthealth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.controller.MedicationController;
import com.smarthealth.entity.Medication;
import com.smarthealth.entity.User;
import com.smarthealth.repository.MedicationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Medication service for managing medications and reminders
 * 
 * @author Smart Health Team
 */
@Service
    private static final Logger log = LoggerFactory.getLogger(MedicationService.class);

    // Constructor
    public MedicationService(MedicationRepository medicationRepository, NotificationService notificationService) {
        this.medicationRepository = medicationRepository;
        this.notificationService = notificationService;
    }
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final NotificationService notificationService;

    /**
     * Get all medications for a user
     */
    public List<Medication> getAllMedications(User user) {
        return medicationRepository.findByUser(user);
    }

    /**
     * Add new medication
     */
    public Medication addMedication(User user, MedicationController.MedicationRequest request) {
        Medication medication = new Medication();
        medication.setUser(user);
        medication.setName(request.getName());
        medication.setDosage(request.getDosage());
        medication.setFrequency(request.getFrequency() != null ? Integer.parseInt(request.getFrequency()) : null);
        medication.setInstructions(request.getInstructions());
        
        if (request.getStartDate() != null) {
            medication.setStartDate(LocalDate.parse(request.getStartDate()).atStartOfDay());
        }
        
        if (request.getEndDate() != null) {
            medication.setEndDate(LocalDate.parse(request.getEndDate()).atStartOfDay());
        }
        
        medication.setReminderEnabled(request.getHasReminders() != null ? request.getHasReminders() : false);
        medication.setCreatedAt(LocalDateTime.now());

        Medication savedMedication = medicationRepository.save(medication);
        
        // Schedule reminders if enabled
        if (savedMedication.getReminderEnabled()) {
            scheduleMedicationReminders(savedMedication);
        }
        
        log.info("Added medication: {} for user: {}", savedMedication.getName(), user.getUsername());
        return savedMedication;
    }

    /**
     * Update medication
     */
    public Medication updateMedication(Long id, MedicationController.MedicationRequest request) {
        Optional<Medication> optionalMedication = medicationRepository.findById(id);
        if (optionalMedication.isEmpty()) {
            throw new RuntimeException("Medication not found with id: " + id);
        }

        Medication medication = optionalMedication.get();
        medication.setName(request.getName());
        medication.setDosage(request.getDosage());
        medication.setFrequency(request.getFrequency() != null ? Integer.parseInt(request.getFrequency()) : null);
        medication.setInstructions(request.getInstructions());
        
        if (request.getStartDate() != null) {
            medication.setStartDate(LocalDate.parse(request.getStartDate()).atStartOfDay());
        }
        
        if (request.getEndDate() != null) {
            medication.setEndDate(LocalDate.parse(request.getEndDate()).atStartOfDay());
        }
        
        medication.setReminderEnabled(request.getHasReminders() != null ? request.getHasReminders() : false);
        medication.setUpdatedAt(LocalDateTime.now());

        return medicationRepository.save(medication);
    }

    /**
     * Delete medication
     */
    public void deleteMedication(Long id) {
        if (!medicationRepository.existsById(id)) {
            throw new RuntimeException("Medication not found with id: " + id);
        }
        
        medicationRepository.deleteById(id);
        log.info("Deleted medication with id: {}", id);
    }

    /**
     * Get medication by ID
     */
    public Medication getMedicationById(Long id) {
        return medicationRepository.findById(id).orElse(null);
    }

    /**
     * Get upcoming medication reminders
     */
    public List<Medication> getUpcomingReminders(User user) {
        // In a real implementation, this would query for medications with reminders
        // scheduled within the next hour
        return medicationRepository.findMedicationsWithReminders(user);
    }

    /**
     * Mark medication as taken
     */
    public void markMedicationTaken(Long id) {
        Optional<Medication> optionalMedication = medicationRepository.findById(id);
        if (optionalMedication.isPresent()) {
            Medication medication = optionalMedication.get();
            medication.setLastDoseTime(LocalDateTime.now().toLocalTime());
            medicationRepository.save(medication);
            
            log.info("Marked medication {} as taken", medication.getName());
        }
    }

    /**
     * Get medication statistics
     */
    public MedicationStatistics getMedicationStatistics(User user) {
        List<Medication> medications = getAllMedications(user);
        
        int totalMedications = medications.size();
        int activeMedications = (int) medications.stream()
                .filter(m -> m.getEndDate() == null || m.getEndDate().isAfter(LocalDateTime.now()))
                .count();
        int withReminders = (int) medications.stream()
                .filter(Medication::getReminderEnabled)
                .count();

        return new MedicationStatistics(totalMedications, activeMedications, withReminders);
    }

    /**
     * Schedule medication reminders
     */
    private void scheduleMedicationReminders(Medication medication) {
        // In a real implementation, this would integrate with a scheduling service
        // For now, just log that reminders are scheduled
        log.info("Scheduled reminders for medication: {}", medication.getName());
    }

    /**
     * Send medication reminder
     */
    public void sendMedicationReminder(Medication medication) {
        if (medication.getReminderEnabled()) {
            notificationService.sendMedicationReminder(
                medication.getUser(),
                medication.getName(),
                LocalDateTime.now()
            );
        }
    }

    // Data class for statistics
    public static class MedicationStatistics {
        private int totalMedications;
        private int activeMedications;
        private int withReminders;

        public MedicationStatistics(int totalMedications, int activeMedications, int withReminders) {
            this.totalMedications = totalMedications;
            this.activeMedications = activeMedications;
            this.withReminders = withReminders;
        }

        public int getTotalMedications() { return totalMedications; }
        public void setTotalMedications(int totalMedications) { this.totalMedications = totalMedications; }

        public int getActiveMedications() { return activeMedications; }
        public void setActiveMedications(int activeMedications) { this.activeMedications = activeMedications; }

        public int getWithReminders() { return withReminders; }
        public void setWithReminders(int withReminders) { this.withReminders = withReminders; }
    }
}
