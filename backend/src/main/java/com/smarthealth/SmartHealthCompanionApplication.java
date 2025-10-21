package com.smarthealth;

import com.smarthealth.util.JavaCompatibilityUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for Smart Health Companion
 * 
 * Features enabled:
 * - Caching for improved performance
 * - Async processing for non-blocking operations
 * - Scheduling for health reminders and data cleanup
 * 
 * @author Smart Health Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class SmartHealthCompanionApplication {

    public static void main(String[] args) {
        // Initialize Java compatibility fixes for Java 22+
        JavaCompatibilityUtils.applyRuntimeFixes();
        
        // Print Java version information
        System.out.println("Java Version: " + JavaCompatibilityUtils.getJavaVersion());
        if (JavaCompatibilityUtils.isJava22OrHigher()) {
            System.out.println("Java 22+ compatibility fixes applied");
        }
        
        SpringApplication.run(SmartHealthCompanionApplication.class, args);
    }
}
