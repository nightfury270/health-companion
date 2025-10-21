package com.smarthealth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.entity.Condition;
import com.smarthealth.entity.Symptom;
import com.smarthealth.repository.ConditionRepository;
import com.smarthealth.repository.SymptomRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Symptom service for symptom checking and analysis
 * 
 * Provides functionality for symptom analysis and condition matching
 * 
 * @author Smart Health Team
 */
@Service
@Transactional
    private static final Logger log = LoggerFactory.getLogger(SymptomService.class);

    // Constructor
    public SymptomService(SymptomRepository symptomRepository, ConditionRepository conditionRepository) {
        this.symptomRepository = symptomRepository;
        this.conditionRepository = conditionRepository;
    }
public class SymptomService {

    private final SymptomRepository symptomRepository;
    private final ConditionRepository conditionRepository;

    /**
     * Analyze symptoms and return possible conditions
     */
    public List<ConditionMatch> analyzeSymptoms(List<String> symptoms) {
        log.info("Analyzing symptoms: {}", symptoms);

        List<ConditionMatch> matches = new ArrayList<>();
        
        // Get all active conditions
        List<Condition> conditions = conditionRepository.findByIsActiveTrue();
        
        for (Condition condition : conditions) {
            double matchScore = calculateMatchScore(symptoms, condition);
            
            if (matchScore > 0.1) { // Minimum threshold
                matches.add(new ConditionMatch(condition, matchScore));
            }
        }
        
        // Sort by match score (highest first)
        matches.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        
        // Return top 5 matches
        return matches.stream().limit(5).collect(Collectors.toList());
    }

    /**
     * Calculate match score between symptoms and condition
     */
    private double calculateMatchScore(List<String> inputSymptoms, Condition condition) {
        // Get symptoms associated with this condition
        List<String> conditionSymptoms = getConditionSymptoms(condition);
        
        if (conditionSymptoms.isEmpty()) {
            return 0.0;
        }
        
        int matches = 0;
        for (String inputSymptom : inputSymptoms) {
            for (String conditionSymptom : conditionSymptoms) {
                if (isSymptomMatch(inputSymptom, conditionSymptom)) {
                    matches++;
                    break;
                }
            }
        }
        
        return (double) matches / conditionSymptoms.size();
    }

    /**
     * Check if two symptoms match
     */
    private boolean isSymptomMatch(String symptom1, String symptom2) {
        String s1 = symptom1.toLowerCase().trim();
        String s2 = symptom2.toLowerCase().trim();
        
        // Exact match
        if (s1.equals(s2)) {
            return true;
        }
        
        // Contains match
        if (s1.contains(s2) || s2.contains(s1)) {
            return true;
        }
        
        // Word-based match
        String[] words1 = s1.split("\\s+");
        String[] words2 = s2.split("\\s+");
        
        for (String word1 : words1) {
            for (String word2 : words2) {
                if (word1.length() > 3 && word2.length() > 3 && 
                    (word1.contains(word2) || word2.contains(word1))) {
                    return true;
                }
            }
        }
        
        return false;
    }

    /**
     * Get symptoms associated with a condition
     */
    private List<String> getConditionSymptoms(Condition condition) {
        // This would typically involve a junction table
        // For now, we'll use a simple mapping approach
        return getConditionSymptomMapping().getOrDefault(condition.getName(), new ArrayList<>());
    }

    /**
     * Get condition-symptom mapping
     */
    @Cacheable("condition-symptoms")
    private Map<String, List<String>> getConditionSymptomMapping() {
        Map<String, List<String>> mapping = new HashMap<>();
        
        mapping.put("Common Cold", Arrays.asList("runny nose", "sneezing", "cough", "sore throat", "fatigue"));
        mapping.put("Flu (Influenza)", Arrays.asList("fever", "chills", "body aches", "fatigue", "headache", "cough"));
        mapping.put("Migraine", Arrays.asList("severe headache", "nausea", "sensitivity to light", "sensitivity to sound"));
        mapping.put("Hypertension", Arrays.asList("headache", "dizziness", "chest pain", "shortness of breath"));
        mapping.put("Diabetes", Arrays.asList("increased thirst", "frequent urination", "fatigue", "blurred vision"));
        mapping.put("Anxiety", Arrays.asList("excessive worry", "restlessness", "fatigue", "difficulty concentrating"));
        mapping.put("Depression", Arrays.asList("persistent sadness", "loss of interest", "fatigue", "sleep problems"));
        
        return mapping;
    }

    /**
     * Get all symptoms
     */
    @Cacheable("symptoms")
    public List<Symptom> getAllSymptoms() {
        return symptomRepository.findByIsActiveTrue();
    }

    /**
     * Get symptoms by category
     */
    @Cacheable("symptoms-by-category")
    public List<Symptom> getSymptomsByCategory(String category) {
        return symptomRepository.findByCategoryAndIsActiveTrue(category);
    }

    /**
     * Get critical symptoms
     */
    public List<Symptom> getCriticalSymptoms() {
        return symptomRepository.findBySeverityAndIsActiveTrue(Symptom.SymptomSeverity.CRITICAL);
    }

    /**
     * Search symptoms by name
     */
    public List<Symptom> searchSymptoms(String query) {
        return symptomRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(query);
    }

    /**
     * Get symptom statistics
     */
    public SymptomStatistics getSymptomStatistics() {
        List<Symptom> allSymptoms = getAllSymptoms();
        
        SymptomStatistics stats = new SymptomStatistics();
        stats.setTotalSymptoms(allSymptoms.size());
        stats.setCriticalSymptoms((int) allSymptoms.stream()
            .filter(s -> s.getSeverity() == Symptom.SymptomSeverity.CRITICAL)
            .count());
        stats.setHighPrioritySymptoms((int) allSymptoms.stream()
            .filter(s -> s.isHighPriority())
            .count());
        
        return stats;
    }

    /**
     * Data class for condition matches
     */
    public static class ConditionMatch {
        private Condition condition;
        private double matchScore;
        private List<String> matchingSymptoms;

        public ConditionMatch(Condition condition, double matchScore) {
            this.condition = condition;
            this.matchScore = matchScore;
            this.matchingSymptoms = new ArrayList<>();
        }

        // Getters and setters
        public Condition getCondition() { return condition; }
        public void setCondition(Condition condition) { this.condition = condition; }

        public double getMatchScore() { return matchScore; }
        public void setMatchScore(double matchScore) { this.matchScore = matchScore; }

        public List<String> getMatchingSymptoms() { return matchingSymptoms; }
        public void setMatchingSymptoms(List<String> matchingSymptoms) { this.matchingSymptoms = matchingSymptoms; }

        public int getMatchPercentage() {
            return (int) Math.round(matchScore * 100);
        }
    }

    /**
     * Data class for symptom statistics
     */
    public static class SymptomStatistics {
        private int totalSymptoms;
        private int criticalSymptoms;
        private int highPrioritySymptoms;

        // Getters and setters
        public int getTotalSymptoms() { return totalSymptoms; }
        public void setTotalSymptoms(int totalSymptoms) { this.totalSymptoms = totalSymptoms; }

        public int getCriticalSymptoms() { return criticalSymptoms; }
        public void setCriticalSymptoms(int criticalSymptoms) { this.criticalSymptoms = criticalSymptoms; }

        public int getHighPrioritySymptoms() { return highPrioritySymptoms; }
        public void setHighPrioritySymptoms(int highPrioritySymptoms) { this.highPrioritySymptoms = highPrioritySymptoms; }
    }
}
