package com.smarthealth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * First Aid service for providing emergency medical guidance
 * 
 * Provides offline-accessible first aid instructions and emergency procedures
 * 
 * @author Smart Health Team
 */
@Service
    private static final Logger log = LoggerFactory.getLogger(FirstAidService.class);

    // Constructor
    public FirstAidService() {}
public class FirstAidService {

    private final Map<String, FirstAidProcedure> procedures = new HashMap<>();

    public FirstAidService() {
        initializeFirstAidProcedures();
    }

    /**
     * Get all available first aid procedures
     */
    public List<FirstAidProcedure> getAllProcedures() {
        return new ArrayList<>(procedures.values());
    }

    /**
     * Get first aid procedure by category
     */
    public List<FirstAidProcedure> getProceduresByCategory(String category) {
        return procedures.values().stream()
                .filter(procedure -> procedure.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    /**
     * Get first aid procedure by name
     */
    public Optional<FirstAidProcedure> getProcedureByName(String name) {
        return procedures.values().stream()
                .filter(procedure -> procedure.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Search first aid procedures
     */
    public List<FirstAidProcedure> searchProcedures(String query) {
        String lowerQuery = query.toLowerCase();
        return procedures.values().stream()
                .filter(procedure -> 
                    procedure.getName().toLowerCase().contains(lowerQuery) ||
                    procedure.getDescription().toLowerCase().contains(lowerQuery) ||
                    procedure.getCategory().toLowerCase().contains(lowerQuery)
                )
                .toList();
    }

    /**
     * Get emergency procedures (high priority)
     */
    public List<FirstAidProcedure> getEmergencyProcedures() {
        return procedures.values().stream()
                .filter(procedure -> procedure.isEmergency())
                .toList();
    }

    /**
     * Get first aid statistics
     */
    public FirstAidStatistics getStatistics() {
        int totalProcedures = procedures.size();
        int emergencyProcedures = (int) procedures.values().stream()
                .filter(FirstAidProcedure::isEmergency)
                .count();
        
        Map<String, Long> categoryCount = procedures.values().stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    FirstAidProcedure::getCategory,
                    java.util.stream.Collectors.counting()
                ));

        return new FirstAidStatistics(totalProcedures, emergencyProcedures, categoryCount);
    }

    /**
     * Initialize first aid procedures database
     */
    private void initializeFirstAidProcedures() {
        // CPR Procedure
        procedures.put("cpr", new FirstAidProcedure(
            "CPR (Cardiopulmonary Resuscitation)",
            "Emergency life-saving procedure for cardiac arrest",
            "emergency",
            true,
            Arrays.asList(
                "Check for responsiveness and breathing",
                "Call emergency services (911/112)",
                "Position victim on firm, flat surface",
                "Place heel of one hand on center of chest",
                "Place other hand on top, interlock fingers",
                "Position shoulders directly over hands",
                "Push hard and fast (2 inches deep, 100-120 compressions/min)",
                "Allow chest to fully recoil between compressions",
                "Continue until help arrives or victim responds"
            ),
            Arrays.asList(
                "Don't perform CPR if victim is breathing normally",
                "Don't give up - continue until medical help arrives",
                "Ensure proper hand placement to avoid injury"
            ),
            15,
            Arrays.asList("Emergency", "Cardiac", "Resuscitation")
        ));

        // Choking Procedure
        procedures.put("choking", new FirstAidProcedure(
            "Choking (Heimlich Maneuver)",
            "Emergency procedure to clear blocked airway",
            "emergency",
            true,
            Arrays.asList(
                "Ask 'Are you choking?' - if they can speak, they're not choking",
                "Stand behind the person, wrap arms around waist",
                "Make a fist with one hand, thumb side against abdomen",
                "Place fist just above navel, below rib cage",
                "Grasp fist with other hand, press into abdomen with quick upward thrusts",
                "Continue until object is expelled or person becomes unconscious",
                "If unconscious, begin CPR"
            ),
            Arrays.asList(
                "Don't slap on the back - this can make choking worse",
                "Don't perform on pregnant women or infants",
                "Seek immediate medical attention after successful treatment"
            ),
            10,
            Arrays.asList("Emergency", "Airway", "Choking")
        ));

        // Burns Procedure
        procedures.put("burns", new FirstAidProcedure(
            "Burn Treatment",
            "First aid for thermal, chemical, or electrical burns",
            "injury",
            false,
            Arrays.asList(
                "Remove person from source of burn",
                "Cool burn with cool (not cold) running water for 10-20 minutes",
                "Remove jewelry or clothing near burn area",
                "Don't remove clothing stuck to burn",
                "Cover burn with sterile, non-adhesive bandage",
                "Don't apply ice, butter, or ointments",
                "Elevate burned area if possible",
                "Seek medical attention for serious burns"
            ),
            Arrays.asList(
                "Don't break blisters",
                "Don't apply ice directly to burn",
                "Don't use cotton balls or fluffy material on burn"
            ),
            8,
            Arrays.asList("Injury", "Burns", "Thermal")
        ));

        // Bleeding Procedure
        procedures.put("bleeding", new FirstAidProcedure(
            "Severe Bleeding Control",
            "Stop life-threatening bleeding",
            "emergency",
            true,
            Arrays.asList(
                "Call emergency services immediately",
                "Apply direct pressure with clean cloth or bandage",
                "Don't remove objects impaled in wound",
                "Elevate injured area above heart level if possible",
                "Apply additional dressings if bleeding continues",
                "Don't remove original dressing",
                "Maintain pressure until help arrives"
            ),
            Arrays.asList(
                "Don't remove objects stuck in wound",
                "Don't apply tourniquet unless trained to do so",
                "Seek immediate medical attention"
            ),
            12,
            Arrays.asList("Emergency", "Bleeding", "Trauma")
        ));

        // Fracture Procedure
        procedures.put("fracture", new FirstAidProcedure(
            "Fracture Management",
            "First aid for suspected broken bones",
            "injury",
            false,
            Arrays.asList(
                "Don't move person unless in immediate danger",
                "Keep injured area still and supported",
                "Apply ice pack wrapped in cloth to reduce swelling",
                "Don't try to realign bones",
                "Immobilize area with splint if trained to do so",
                "Check for circulation beyond injury site",
                "Seek medical attention immediately"
            ),
            Arrays.asList(
                "Don't move person with suspected spine injury",
                "Don't apply heat to fracture",
                "Don't try to push bones back into place"
            ),
            10,
            Arrays.asList("Injury", "Fracture", "Bone")
        ));

        // Heat Stroke Procedure
        procedures.put("heat_stroke", new FirstAidProcedure(
            "Heat Stroke Treatment",
            "Emergency treatment for severe heat-related illness",
            "emergency",
            true,
            Arrays.asList(
                "Call emergency services immediately",
                "Move person to cool, shaded area",
                "Remove excess clothing",
                "Cool person with water, ice packs, or wet cloths",
                "Apply ice packs to neck, armpits, and groin",
                "Fan person to increase evaporation",
                "Monitor breathing and consciousness",
                "Don't give fluids if person is unconscious"
            ),
            Arrays.asList(
                "Don't give alcohol or caffeine",
                "Don't leave person alone",
                "Heat stroke is life-threatening - seek immediate help"
            ),
            14,
            Arrays.asList("Emergency", "Heat", "Temperature")
        ));

        // Hypothermia Procedure
        procedures.put("hypothermia", new FirstAidProcedure(
            "Hypothermia Treatment",
            "Emergency treatment for dangerously low body temperature",
            "emergency",
            true,
            Arrays.asList(
                "Call emergency services immediately",
                "Move person to warm, dry area",
                "Remove wet clothing",
                "Wrap person in warm blankets or clothing",
                "Apply warm (not hot) compresses to chest, neck, and groin",
                "Don't apply heat directly to arms and legs",
                "Give warm, non-alcoholic beverages if conscious",
                "Monitor breathing and pulse"
            ),
            Arrays.asList(
                "Don't use hot water or heating pads",
                "Don't massage or rub person vigorously",
                "Don't give alcohol or caffeine"
            ),
            12,
            Arrays.asList("Emergency", "Cold", "Temperature")
        ));

        log.info("Initialized {} first aid procedures", procedures.size());
    }

    // Data classes
    public static class FirstAidProcedure {
        private String name;
        private String description;
        private String category;
        private boolean emergency;
        private List<String> steps;
        private List<String> warnings;
        private int estimatedTimeMinutes;
        private List<String> tags;

        public FirstAidProcedure(String name, String description, String category, boolean emergency,
                               List<String> steps, List<String> warnings, int estimatedTimeMinutes, List<String> tags) {
            this.name = name;
            this.description = description;
            this.category = category;
            this.emergency = emergency;
            this.steps = steps;
            this.warnings = warnings;
            this.estimatedTimeMinutes = estimatedTimeMinutes;
            this.tags = tags;
        }

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public boolean isEmergency() { return emergency; }
        public void setEmergency(boolean emergency) { this.emergency = emergency; }

        public List<String> getSteps() { return steps; }
        public void setSteps(List<String> steps) { this.steps = steps; }

        public List<String> getWarnings() { return warnings; }
        public void setWarnings(List<String> warnings) { this.warnings = warnings; }

        public int getEstimatedTimeMinutes() { return estimatedTimeMinutes; }
        public void setEstimatedTimeMinutes(int estimatedTimeMinutes) { this.estimatedTimeMinutes = estimatedTimeMinutes; }

        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
    }

    public static class FirstAidStatistics {
        private int totalProcedures;
        private int emergencyProcedures;
        private Map<String, Long> categoryCount;

        public FirstAidStatistics(int totalProcedures, int emergencyProcedures, Map<String, Long> categoryCount) {
            this.totalProcedures = totalProcedures;
            this.emergencyProcedures = emergencyProcedures;
            this.categoryCount = categoryCount;
        }

        public int getTotalProcedures() { return totalProcedures; }
        public void setTotalProcedures(int totalProcedures) { this.totalProcedures = totalProcedures; }

        public int getEmergencyProcedures() { return emergencyProcedures; }
        public void setEmergencyProcedures(int emergencyProcedures) { this.emergencyProcedures = emergencyProcedures; }

        public Map<String, Long> getCategoryCount() { return categoryCount; }
        public void setCategoryCount(Map<String, Long> categoryCount) { this.categoryCount = categoryCount; }
    }
}
