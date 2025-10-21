package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.service.FirstAidService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

/**
 * First Aid controller for emergency medical guidance
 * 
 * Provides offline-accessible first aid instructions and emergency procedures
 * 
 * @author Smart Health Team
 */

@RestController
@RequestMapping("/api/firstaid")
@CrossOrigin(origins = "*", maxAge = 3600)
    @GetMapping
    @GetMapping("/category/{category}")
    @GetMapping("/procedure/{name}")
    @GetMapping("/search")
    @GetMapping("/emergency")
    @GetMapping("/statistics")
    @GetMapping("/public/emergency")
    @GetMapping("/public")
    @GetMapping("/public/search")
public class FirstAidController {

    private final FirstAidService firstAidService;
    private final String message;

    // Constructor
    public FirstAidController(FirstAidService firstAidService, String message) {
        this.firstAidService = firstAidService;
        this.message = message;
    }

    private final FirstAidService firstAidService;

        /**
         * Get all first aid procedures
         */
        @GetMapping
        public ResponseEntity<?> getAllProcedures() {
            try {
                List<FirstAidService.FirstAidProcedure> procedures = firstAidService.getAllProcedures();
                return ResponseEntity.ok(procedures);

            } catch (Exception e) {
                log.error("Error getting first aid procedures", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get procedures: " + e.getMessage()));
            }
        }

        /**
         * Get first aid procedures by category
         */
        @GetMapping("/category/{category}")
        public ResponseEntity<?> getProceduresByCategory(@PathVariable String category) {
            try {
                List<FirstAidService.FirstAidProcedure> procedures = firstAidService.getProceduresByCategory(category);
                return ResponseEntity.ok(procedures);

            } catch (Exception e) {
                log.error("Error getting procedures by category", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get procedures by category: " + e.getMessage()));
            }
        }

        /**
         * Get first aid procedure by name
         */
        @GetMapping("/procedure/{name}")
        public ResponseEntity<?> getProcedureByName(@PathVariable String name) {
            try {
                Optional<FirstAidService.FirstAidProcedure> procedure = firstAidService.getProcedureByName(name);

                if (procedure.isPresent()) {
                    return ResponseEntity.ok(procedure.get());
                } else {
                    return ResponseEntity.notFound().build();
                }

            } catch (Exception e) {
                log.error("Error getting procedure by name", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get procedure: " + e.getMessage()));
            }
        }

        /**
         * Search first aid procedures
         */
        @GetMapping("/search")
        public ResponseEntity<?> searchProcedures(@RequestParam String query) {
            try {
                List<FirstAidService.FirstAidProcedure> procedures = firstAidService.searchProcedures(query);
                return ResponseEntity.ok(procedures);

            } catch (Exception e) {
                log.error("Error searching procedures", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to search procedures: " + e.getMessage()));
            }
        }

        /**
         * Get emergency procedures
         */
        @GetMapping("/emergency")
        public ResponseEntity<?> getEmergencyProcedures() {
            try {
                List<FirstAidService.FirstAidProcedure> procedures = firstAidService.getEmergencyProcedures();
                return ResponseEntity.ok(procedures);

            } catch (Exception e) {
                log.error("Error getting emergency procedures", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get emergency procedures: " + e.getMessage()));
            }
        }

        /**
         * Get first aid statistics
         */
        @GetMapping("/statistics")
        public ResponseEntity<?> getStatistics() {
            try {
                FirstAidService.FirstAidStatistics statistics = firstAidService.getStatistics();
                return ResponseEntity.ok(statistics);

            } catch (Exception e) {
                log.error("Error getting first aid statistics", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get statistics: " + e.getMessage()));
            }
        }

        /**
         * Public access to emergency procedures (no authentication required)
         */
        @GetMapping("/public/emergency")
        public ResponseEntity<?> getPublicEmergencyProcedures() {
            try {
                List<FirstAidService.FirstAidProcedure> procedures = firstAidService.getEmergencyProcedures();
                return ResponseEntity.ok(procedures);

            } catch (Exception e) {
                log.error("Error getting public emergency procedures", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get emergency procedures: " + e.getMessage()));
            }
        }

        /**
         * Public access to all procedures (no authentication required)
         */
        @GetMapping("/public")
        public ResponseEntity<?> getPublicProcedures() {
            try {
                List<FirstAidService.FirstAidProcedure> procedures = firstAidService.getAllProcedures();
                return ResponseEntity.ok(procedures);

            } catch (Exception e) {
                log.error("Error getting public procedures", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get procedures: " + e.getMessage()));
            }
        }

        /**
         * Public search procedures (no authentication required)
         */
        @GetMapping("/public/search")
        public ResponseEntity<?> searchPublicProcedures(@RequestParam String query) {
            try {
                List<FirstAidService.FirstAidProcedure> procedures = firstAidService.searchProcedures(query);
                return ResponseEntity.ok(procedures);

            } catch (Exception e) {
                log.error("Error searching public procedures", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to search procedures: " + e.getMessage()));
            }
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