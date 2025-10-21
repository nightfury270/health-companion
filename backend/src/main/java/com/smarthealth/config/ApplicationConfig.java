package com.smarthealth.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Application configuration for Smart Health Companion
 * 
 * Features:
 * - Cache configuration
 * - HTTP client configuration
 * - External API configuration
 * 
 * @author Smart Health Team
 */
@Configuration
@EnableScheduling
    private static final Logger log = LoggerFactory.getLogger(ApplicationConfig.class);

    // Constructor
    public ApplicationConfig(String apiKey, String baseUrl, String accountSid, String authToken, String phoneNumber) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.phoneNumber = phoneNumber;
    }
public class ApplicationConfig {

    @Value("${app.google.places.api.key}")
    private String googlePlacesApiKey;

    @Value("${app.google.places.api.base-url}")
    private String googlePlacesBaseUrl;

    @Value("${app.twilio.account-sid}")
    private String twilioAccountSid;

    @Value("${app.twilio.auth-token}")
    private String twilioAuthToken;

    @Value("${app.twilio.phone-number}")
    private String twilioPhoneNumber;

    /**
     * Cache manager configuration
     */
    @Bean
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        
        // Define cache names
        cacheManager.setCacheNames(java.util.Arrays.asList(
            "symptoms",
            "firstAid",
            "healthcareFacilities",
            "userHealthData",
            "emergencyContacts"
        ));
        
        cacheManager.setAllowNullValues(false);
        return cacheManager;
    }

    /**
     * Rest template for HTTP requests
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * Web client for reactive HTTP requests
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
            .baseUrl(googlePlacesBaseUrl)
            .defaultHeader("Accept", "application/json")
            .build();
    }

    /**
     * Google Places API configuration
     */
    @Bean
    public GooglePlacesConfig googlePlacesConfig() {
        return new GooglePlacesConfig(googlePlacesApiKey, googlePlacesBaseUrl);
    }

    /**
     * Twilio SMS configuration
     */
    @Bean
    public TwilioConfig twilioConfig() {
        return new TwilioConfig(twilioAccountSid, twilioAuthToken, twilioPhoneNumber);
    }

    /**
     * Google Places API configuration class
     */
    public static class GooglePlacesConfig {
        private final String apiKey;
        private final String baseUrl;

        public GooglePlacesConfig(String apiKey, String baseUrl) {
            this.apiKey = apiKey;
            this.baseUrl = baseUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public String getBaseUrl() {
            return baseUrl;
        }
    }

    /**
     * Twilio SMS configuration class
     */
    public static class TwilioConfig {
        private final String accountSid;
        private final String authToken;
        private final String phoneNumber;

        public TwilioConfig(String accountSid, String authToken, String phoneNumber) {
            this.accountSid = accountSid;
            this.authToken = authToken;
            this.phoneNumber = phoneNumber;
        }

        public String getAccountSid() {
            return accountSid;
        }

        public String getAuthToken() {
            return authToken;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }
    }
}
