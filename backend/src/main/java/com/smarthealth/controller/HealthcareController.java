package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.config.ApplicationConfig;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.ArrayList;
import java.util.List;

/**
 * Healthcare controller for finding nearby healthcare facilities
 * 
 * Provides endpoints for locating doctors, hospitals, and pharmacies
 * 
 * @author Smart Health Team
 */

@RestController
@RequestMapping("/api/healthcare")
@CrossOrigin(origins = "*", maxAge = 3600)
    @GetMapping("/nearby")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5000") Integer radius,
            @RequestParam(required = false) String type,
    @GetMapping("/hospitals")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10000") Integer radius,
    @GetMapping("/pharmacies")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5000") Integer radius,
    @GetMapping("/doctors")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5000") Integer radius,
    @GetMapping("/details/{placeId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class HealthcareController {

    private final WebClient webClient;
    private final String placeId;
    private final String name;
    private final String address;
    private final String phoneNumber;
    private final Double rating;
    private final String website;
    private final Double latitude;
    private final Double longitude;
    private final Boolean isOpen;
    private final String type;
    private final String message;
    private final List<HealthcareFacility> facilities;
    private final int totalResults;
    private final String message;

    // Constructor
    public HealthcareController(WebClient webClient, String placeId, String name, String address, String phoneNumber, Double rating, String website, Double latitude, Double longitude, Boolean isOpen, String type, String message, List<HealthcareFacility> facilities, int totalResults, String message) {
        this.webClient = webClient;
        this.placeId = placeId;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.rating = rating;
        this.website = website;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isOpen = isOpen;
        this.type = type;
        this.message = message;
        this.facilities = facilities;
        this.totalResults = totalResults;
        this.message = message;
    }

    private final ApplicationConfig.GooglePlacesConfig googlePlacesConfig;
        private final WebClient webClient;

        /**
         * Find nearby healthcare facilities
         */
        @GetMapping("/nearby")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> findNearbyHealthcare(
                @RequestParam Double latitude,
                @RequestParam Double longitude,
                @RequestParam(defaultValue = "5000") Integer radius,
                @RequestParam(required = false) String type,
                Authentication authentication) {
            try {
                log.info("Finding nearby healthcare facilities for location: {}, {}", latitude, longitude);

                List<HealthcareFacility> facilities = searchNearbyPlaces(latitude, longitude, radius, type);

                return ResponseEntity.ok(new HealthcareResponse(
                    "Healthcare facilities found successfully",
                    facilities,
                    facilities.size()
                ));

            } catch (Exception e) {
                log.error("Error finding nearby healthcare facilities", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to find healthcare facilities: " + e.getMessage()));
            }
        }

        /**
         * Find hospitals nearby
         */
        @GetMapping("/hospitals")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> findNearbyHospitals(
                @RequestParam Double latitude,
                @RequestParam Double longitude,
                @RequestParam(defaultValue = "10000") Integer radius,
                Authentication authentication) {
            try {
                List<HealthcareFacility> hospitals = searchNearbyPlaces(latitude, longitude, radius, "hospital");

                return ResponseEntity.ok(new HealthcareResponse(
                    "Hospitals found successfully",
                    hospitals,
                    hospitals.size()
                ));

            } catch (Exception e) {
                log.error("Error finding nearby hospitals", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to find hospitals: " + e.getMessage()));
            }
        }

        /**
         * Find pharmacies nearby
         */
        @GetMapping("/pharmacies")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> findNearbyPharmacies(
                @RequestParam Double latitude,
                @RequestParam Double longitude,
                @RequestParam(defaultValue = "5000") Integer radius,
                Authentication authentication) {
            try {
                List<HealthcareFacility> pharmacies = searchNearbyPlaces(latitude, longitude, radius, "pharmacy");

                return ResponseEntity.ok(new HealthcareResponse(
                    "Pharmacies found successfully",
                    pharmacies,
                    pharmacies.size()
                ));

            } catch (Exception e) {
                log.error("Error finding nearby pharmacies", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to find pharmacies: " + e.getMessage()));
            }
        }

        /**
         * Find doctors nearby
         */
        @GetMapping("/doctors")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> findNearbyDoctors(
                @RequestParam Double latitude,
                @RequestParam Double longitude,
                @RequestParam(defaultValue = "5000") Integer radius,
                Authentication authentication) {
            try {
                List<HealthcareFacility> doctors = searchNearbyPlaces(latitude, longitude, radius, "doctor");

                return ResponseEntity.ok(new HealthcareResponse(
                    "Doctors found successfully",
                    doctors,
                    doctors.size()
                ));

            } catch (Exception e) {
                log.error("Error finding nearby doctors", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to find doctors: " + e.getMessage()));
            }
        }

        /**
         * Get healthcare facility details
         */
        @GetMapping("/details/{placeId}")
        @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
        public ResponseEntity<?> getHealthcareDetails(@PathVariable String placeId, Authentication authentication) {
            try {
                HealthcareFacility facility = getPlaceDetails(placeId);

                return ResponseEntity.ok(facility);

            } catch (Exception e) {
                log.error("Error getting healthcare facility details", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get facility details: " + e.getMessage()));
            }
        }

        /**
         * Search nearby places using Google Places API
         */
        private List<HealthcareFacility> searchNearbyPlaces(Double latitude, Double longitude, Integer radius, String type) {
            try {
                // In a real implementation, this would call Google Places API
                // For now, return mock data
                return getMockHealthcareFacilities(latitude, longitude, type);

            } catch (Exception e) {
                log.error("Error calling Google Places API", e);
                return getMockHealthcareFacilities(latitude, longitude, type);
            }
        }

        /**
         * Get place details from Google Places API
         */
        private HealthcareFacility getPlaceDetails(String placeId) {
            // In a real implementation, this would call Google Places API
            // For now, return mock data
            return HealthcareFacility.builder()
                    .placeId(placeId)
                    .name("Sample Healthcare Facility")
                    .address("123 Main Street, City, State")
                    .phoneNumber("(555) 123-4567")
                    .rating(4.5)
                    .website("https://example.com")
                    .latitude(40.7128)
                    .longitude(-74.0060)
                    .isOpen(true)
                    .build();
        }

        /**
         * Get mock healthcare facilities data
         */
        private List<HealthcareFacility> getMockHealthcareFacilities(Double latitude, Double longitude, String type) {
            List<HealthcareFacility> facilities = new ArrayList<>();

            if (type == null || "hospital".equals(type) || "all".equals(type)) {
                facilities.add(HealthcareFacility.builder()
                        .placeId("hospital_1")
                        .name("City General Hospital")
                        .address("123 Main Street, City, State 12345")
                        .phoneNumber("(555) 123-4567")
                        .rating(4.2)
                        .website("https://citygeneral.com")
                        .latitude(latitude + 0.001)
                        .longitude(longitude + 0.001)
                        .isOpen(true)
                        .type("hospital")
                        .build());
            }

            if (type == null || "pharmacy".equals(type) || "all".equals(type)) {
                facilities.add(HealthcareFacility.builder()
                        .placeId("pharmacy_1")
                        .name("Health Plus Pharmacy")
                        .address("456 Oak Avenue, City, State 12345")
                        .phoneNumber("(555) 456-7890")
                        .rating(4.0)
                        .website("https://healthplus.com")
                        .latitude(latitude - 0.001)
                        .longitude(longitude + 0.001)
                        .isOpen(true)
                        .type("pharmacy")
                        .build());
            }

            if (type == null || "doctor".equals(type) || "all".equals(type)) {
                facilities.add(HealthcareFacility.builder()
                        .placeId("doctor_1")
                        .name("Dr. Smith Family Practice")
                        .address("789 Pine Street, City, State 12345")
                        .phoneNumber("(555) 789-0123")
                        .rating(4.5)
                        .website("https://drsmith.com")
                        .latitude(latitude + 0.002)
                        .longitude(longitude - 0.001)
                        .isOpen(false)
                        .type("doctor")
                        .build());
            }

            return facilities;
        }

        // Data classes
        public static class HealthcareFacility {
            private String placeId;
            private String name;
            private String address;
            private String phoneNumber;
            private Double rating;
            private String website;
            private Double latitude;
            private Double longitude;
            private Boolean isOpen;
            private String type;

            public static Builder builder() {
                return new Builder();
            }

            public static class Builder {
                private HealthcareFacility facility = new HealthcareFacility();

                public Builder placeId(String placeId) { facility.placeId = placeId; return this; }
                public Builder name(String name) { facility.name = name; return this; }
                public Builder address(String address) { facility.address = address; return this; }
                public Builder phoneNumber(String phoneNumber) { facility.phoneNumber = phoneNumber; return this; }
                public Builder rating(Double rating) { facility.rating = rating; return this; }
                public Builder website(String website) { facility.website = website; return this; }
                public Builder latitude(Double latitude) { facility.latitude = latitude; return this; }
                public Builder longitude(Double longitude) { facility.longitude = longitude; return this; }
                public Builder isOpen(Boolean isOpen) { facility.isOpen = isOpen; return this; }
                public Builder type(String type) { facility.type = type; return this; }

                public HealthcareFacility build() { return facility; }
            }

            // Getters and setters
            public String getPlaceId() { return placeId; }
            public void setPlaceId(String placeId) { this.placeId = placeId; }

            public String getName() { return name; }
            public void setName(String name) { this.name = name; }

            public String getAddress() { return address; }
            public void setAddress(String address) { this.address = address; }

            public String getPhoneNumber() { return phoneNumber; }
            public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

            public Double getRating() { return rating; }
            public void setRating(Double rating) { this.rating = rating; }

            public String getWebsite() { return website; }
            public void setWebsite(String website) { this.website = website; }

            public Double getLatitude() { return latitude; }
            public void setLatitude(Double latitude) { this.latitude = latitude; }

            public Double getLongitude() { return longitude; }
            public void setLongitude(Double longitude) { this.longitude = longitude; }

            public Boolean getIsOpen() { return isOpen; }
            public void setIsOpen(Boolean isOpen) { this.isOpen = isOpen; }

            public String getType() { return type; }
            public void setType(String type) { this.type = type; }
        }

        public static class HealthcareResponse {
            private String message;
            private List<HealthcareFacility> facilities;
            private int totalResults;

            public HealthcareResponse(String message, List<HealthcareFacility> facilities, int totalResults) {
                this.message = message;
                this.facilities = facilities;
                this.totalResults = totalResults;
            }

            public String getMessage() { return message; }
            public void setMessage(String message) { this.message = message; }

            public List<HealthcareFacility> getFacilities() { return facilities; }
            public void setFacilities(List<HealthcareFacility> facilities) { this.facilities = facilities; }

            public int getTotalResults() { return totalResults; }
            public void setTotalResults(int totalResults) { this.totalResults = totalResults; }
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