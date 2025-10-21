package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.entity.Symptom;
import com.smarthealth.service.SymptomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * Symptom controller for symptom checking and analysis
 * 
 * Provides endpoints for symptom analysis and medical condition suggestions
 * 
 * @author Smart Health Team
 */
@RestController
@RequestMapping("/api/symptoms")
@CrossOrigin(origins = "*", maxAge = 3600)
    private static final Logger log = LoggerFactory.getLogger(SymptomController.class);

    // Constructor
    public SymptomController(SymptomService symptomService) {
        this.symptomService = symptomService;
    }
public class SymptomController {

    private final SymptomService symptomService;

    /**
     * Analyze symptoms and get possible conditions
     */
    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeSymptoms(@RequestBody SymptomAnalysisRequest request) {
        try {
            log.info("Analyzing symptoms: {}", request.getSymptoms());
            
            List<SymptomService.ConditionMatch> matches = symptomService.analyzeSymptoms(request.getSymptoms());
            
            return ResponseEntity.ok(new SymptomAnalysisResponse(
                "Analysis completed successfully",
                matches,
                matches.size()
            ));
            
        } catch (Exception e) {
            log.error("Error analyzing symptoms", e);
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Failed to analyze symptoms: " + e.getMessage()));
        }
    }

    /**
     * Get all symptoms
     */
    @GetMapping
    public ResponseEntity<?> getAllSymptoms() {
        try {
            List<Symptom> symptoms = symptomService.getAllSymptoms();
            return ResponseEntity.ok(symptoms);
            
        } catch (Exception e) {
            log.error("Error getting symptoms", e);
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Failed to get symptoms: " + e.getMessage()));
        }
    }

    /**
     * Get symptoms by category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<?> getSymptomsByCategory(@PathVariable String category) {
        try {
            List<Symptom> symptoms = symptomService.getSymptomsByCategory(category);
            return ResponseEntity.ok(symptoms);
            
        } catch (Exception e) {
            log.error("Error getting symptoms by category", e);
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Failed to get symptoms by category: " + e.getMessage()));
        }
    }

    /**
     * Get critical symptoms
     */
    @GetMapping("/critical")
    public ResponseEntity<?> getCriticalSymptoms() {
        try {
            List<Symptom> symptoms = symptomService.getCriticalSymptoms();
            return ResponseEntity.ok(symptoms);
            
        } catch (Exception e) {
            log.error("Error getting critical symptoms", e);
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Failed to get critical symptoms: " + e.getMessage()));
        }
    }

    /**
     * Search symptoms by name
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchSymptoms(@RequestParam String query) {
        try {
            List<Symptom> symptoms = symptomService.searchSymptoms(query);
            return ResponseEntity.ok(symptoms);
            
        } catch (Exception e) {
            log.error("Error searching symptoms", e);
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Failed to search symptoms: " + e.getMessage()));
        }
    }

    /**
     * Get symptom statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getSymptomStatistics() {
        try {
            SymptomService.SymptomStatistics stats = symptomService.getSymptomStatistics();
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Error getting symptom statistics", e);
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Failed to get symptom statistics: " + e.getMessage()));
        }
    }

    /**
     * Public symptom analysis (no authentication required)
     */
    @PostMapping("/public/analyze")
    public ResponseEntity<?> analyzeSymptomsPublic(@RequestBody SymptomAnalysisRequest request) {
        try {
            log.info("Public symptom analysis: {}", request.getSymptoms());
            
            List<SymptomService.ConditionMatch> matches = symptomService.analyzeSymptoms(request.getSymptoms());
            
            return ResponseEntity.ok(new SymptomAnalysisResponse(
                "Analysis completed successfully",
                matches,
                matches.size()
            ));
            
        } catch (Exception e) {
            log.error("Error in public symptom analysis", e);
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Failed to analyze symptoms: " + e.getMessage()));
        }
    }

    /**
     * Get public symptom database
     */
    @GetMapping("/public")
    public ResponseEntity<?> getPublicSymptoms() {
        try {
            List<Symptom> symptoms = symptomService.getAllSymptoms();
            return ResponseEntity.ok(symptoms);
            
        } catch (Exception e) {
            log.error("Error getting public symptoms", e);
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Failed to get symptoms: " + e.getMessage()));
        }
    }

    // Request DTOs
    public static class SymptomAnalysisRequest {
        private List<String> symptoms;

        public List<String> getSymptoms() { return symptoms; }
        public void setSymptoms(List<String> symptoms) { this.symptoms = symptoms; }
    }

    // Response DTOs
    public static class SymptomAnalysisResponse {
        private String message;
        private List<SymptomService.ConditionMatch> conditions;
        private int totalMatches;

        public SymptomAnalysisResponse(String message, List<SymptomService.ConditionMatch> conditions, int totalMatches) {
            this.message = message;
            this.conditions = conditions;
            this.totalMatches = totalMatches;
        }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public List<SymptomService.ConditionMatch> getConditions() { return conditions; }
        public void setConditions(List<SymptomService.ConditionMatch> conditions) { this.conditions = conditions; }

        public int getTotalMatches() { return totalMatches; }
        public void setTotalMatches(int totalMatches) { this.totalMatches = totalMatches; }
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
}
