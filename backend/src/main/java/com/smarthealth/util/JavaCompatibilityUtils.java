package com.smarthealth.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Java Compatibility Utilities
 * Handles compatibility issues between different Java versions
 */
public class JavaCompatibilityUtils {
    
    private static boolean isJava22OrHigher = false;
    private static boolean compatibilityInitialized = false;
    
    static {
        initializeCompatibility();
    }
    
    /**
     * Initialize Java version compatibility
     */
    private static void initializeCompatibility() {
        if (compatibilityInitialized) {
            return;
        }
        
        try {
            String javaVersion = System.getProperty("java.version");
            String[] versionParts = javaVersion.split("\\.");
            int majorVersion = Integer.parseInt(versionParts[0]);
            
            isJava22OrHigher = majorVersion >= 22;
            
            if (isJava22OrHigher) {
                // Apply Java 22+ compatibility fixes
                applyJava22CompatibilityFixes();
            }
            
            compatibilityInitialized = true;
        } catch (Exception e) {
            // If we can't determine version, assume compatibility issues
            isJava22OrHigher = true;
            try {
                applyJava22CompatibilityFixes();
            } catch (Exception ex) {
                // Ignore compatibility fix failures
            }
        }
    }
    
    /**
     * Apply compatibility fixes for Java 22+
     */
    private static void applyJava22CompatibilityFixes() {
        try {
            // Add JVM arguments for module access
            addModuleAccess();
            
            // Fix TypeTag enum access if possible
            fixTypeTagAccess();
            
        } catch (Exception e) {
            // Ignore compatibility fix failures
            System.err.println("Warning: Could not apply all Java 22+ compatibility fixes: " + e.getMessage());
        }
    }
    
    /**
     * Add module access for reflection
     */
    private static void addModuleAccess() {
        try {
            // This is handled by Maven compiler args, but we can also try runtime fixes
            System.setProperty("jdk.module.illegalAccess", "permit");
        } catch (Exception e) {
            // Ignore if not supported
        }
    }
    
    /**
     * Fix TypeTag enum access for Lombok compatibility
     */
    private static void fixTypeTagAccess() {
        try {
            // Try to make TypeTag enum accessible
            Class<?> typeTagClass = Class.forName("com.sun.tools.javac.code.TypeTag");
            if (typeTagClass != null) {
                // Make the class accessible
                Field[] fields = typeTagClass.getDeclaredFields();
                for (Field field : fields) {
                    field.setAccessible(true);
                }
                
                // Make methods accessible
                Method[] methods = typeTagClass.getDeclaredMethods();
                for (Method method : methods) {
                    method.setAccessible(true);
                }
            }
        } catch (Exception e) {
            // TypeTag class not found or not accessible - this is expected in some cases
        }
    }
    
    /**
     * Check if running on Java 22 or higher
     */
    public static boolean isJava22OrHigher() {
        return isJava22OrHigher;
    }
    
    /**
     * Get Java version information
     */
    public static String getJavaVersion() {
        return System.getProperty("java.version");
    }
    
    /**
     * Check if compatibility fixes are applied
     */
    public static boolean isCompatibilityInitialized() {
        return compatibilityInitialized;
    }
    
    /**
     * Apply runtime compatibility fixes
     */
    public static void applyRuntimeFixes() {
        if (isJava22OrHigher) {
            try {
                // Set system properties for better compatibility
                System.setProperty("jdk.module.illegalAccess", "permit");
                System.setProperty("jdk.module.upgrade.path", "java.base");
                
                // Try to enable reflection access
                try {
                    Class<?> moduleClass = Class.forName("java.lang.Module");
                    if (moduleClass != null) {
                        // Enable reflection access for all modules
                        System.setProperty("jdk.module.illegalAccess", "permit");
                    }
                } catch (Exception e) {
                    // Ignore if not supported
                }
                
            } catch (Exception e) {
                // Ignore compatibility fix failures
            }
        }
    }
}
