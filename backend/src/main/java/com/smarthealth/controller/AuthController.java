package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.dto.request.LoginRequest;
import com.smarthealth.dto.request.SignupRequest;
import com.smarthealth.dto.response.JwtResponse;
import com.smarthealth.entity.Role;
import com.smarthealth.entity.User;
import com.smarthealth.repository.RoleRepository;
import com.smarthealth.security.JwtUtils;
import com.smarthealth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Authentication controller for user login and registration
 * 
 * Handles user authentication, registration, and JWT token management
 * 
 * @author Smart Health Team
 */

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
    @PostMapping("/signin")
    @PostMapping("/signup")
    @PostMapping("/refresh")
    @PostMapping("/signout")
    @GetMapping("/me")
    @GetMapping("/check-username")
    @GetMapping("/check-email")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final String message;
    private final String message;
    private final boolean available;
    private final boolean available;

    // Constructor
    public AuthController(AuthenticationManager authenticationManager, UserService userService, RoleRepository roleRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils, String message, String message, boolean available, boolean available) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.message = message;
        this.message = message;
        this.available = available;
        this.available = available;
    }

    private final AuthenticationManager authenticationManager;
        private final UserService userService;
        private final RoleRepository roleRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtUtils jwtUtils;

        /**
         * User login endpoint
         */
        @PostMapping("/signin")
        public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
            log.info("User login attempt: {}", loginRequest.getUsername());

            try {
                Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
                String jwt = jwtUtils.generateJwtToken(authentication);

                UserService.UserPrincipal userPrincipal = (UserService.UserPrincipal) authentication.getPrincipal();
                List<String> roles = userPrincipal.getAuthorities().stream()
                        .map(item -> item.getAuthority())
                        .collect(Collectors.toList());

                // Update last login time
                userService.updateLastLogin(loginRequest.getUsername());

                log.info("User login successful: {}", loginRequest.getUsername());

                return ResponseEntity.ok(new JwtResponse(jwt,
                        userPrincipal.getId(),
                        userPrincipal.getUsername(),
                        userPrincipal.getEmail(),
                        roles));

            } catch (Exception e) {
                log.error("User login failed: {}", loginRequest.getUsername(), e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid username or password"));
            }
        }

        /**
         * User registration endpoint
         */
        @PostMapping("/signup")
        public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
            log.info("User registration attempt: {}", signUpRequest.getUsername());

            try {
                // Check if username exists
                if (userService.existsByUsername(signUpRequest.getUsername())) {
                    return ResponseEntity.badRequest()
                            .body(new ErrorResponse("Error: Username is already taken!"));
                }

                // Check if email exists
                if (userService.existsByEmail(signUpRequest.getEmail())) {
                    return ResponseEntity.badRequest()
                            .body(new ErrorResponse("Error: Email is already in use!"));
                }

                // Create new user account
                User user = User.builder()
                        .username(signUpRequest.getUsername())
                        .email(signUpRequest.getEmail())
                        .password(signUpRequest.getPassword())
                        .firstName(signUpRequest.getFirstName())
                        .lastName(signUpRequest.getLastName())
                        .phoneNumber(signUpRequest.getPhoneNumber())
                        .gender(signUpRequest.getGender())
                        .age(signUpRequest.getAge())
                        .address(signUpRequest.getAddress())
                        .build();

                // Set default role
                Set<String> strRoles = signUpRequest.getRoles();
                Set<Role> roles = new HashSet<>();

                if (strRoles == null || strRoles.isEmpty()) {
                    Role userRole = roleRepository.findByName(Role.Constants.ROLE_USER)
                            .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                    roles.add(userRole);
                } else {
                    strRoles.forEach(role -> {
                        switch (role) {
                            case "admin":
                                Role adminRole = roleRepository.findByName(Role.Constants.ROLE_ADMIN)
                                        .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                                roles.add(adminRole);
                                break;
                            case "doctor":
                                Role doctorRole = roleRepository.findByName(Role.Constants.ROLE_DOCTOR)
                                        .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                                roles.add(doctorRole);
                                break;
                            case "nurse":
                                Role nurseRole = roleRepository.findByName(Role.Constants.ROLE_NURSE)
                                        .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                                roles.add(nurseRole);
                                break;
                            default:
                                Role userRole = roleRepository.findByName(Role.Constants.ROLE_USER)
                                        .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                                roles.add(userRole);
                        }
                    });
                }

                user.setRoles(roles);
                User registeredUser = userService.registerUser(user, strRoles);

                log.info("User registration successful: {}", signUpRequest.getUsername());

                return ResponseEntity.ok(new SuccessResponse("User registered successfully!"));

            } catch (Exception e) {
                log.error("User registration failed: {}", signUpRequest.getUsername(), e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Error: Registration failed. " + e.getMessage()));
            }
        }

        /**
         * Refresh JWT token endpoint
         */
        @PostMapping("/refresh")
        public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String authHeader) {
            try {
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String jwt = authHeader.substring(7);

                    if (jwtUtils.validateJwtToken(jwt)) {
                        String username = jwtUtils.getUserNameFromJwtToken(jwt);
                        User user = userService.getUserByUsername(username);

                        // Generate new token
                        String newJwt = jwtUtils.generateTokenFromUsername(username);

                        List<String> roles = user.getRoles().stream()
                                .map(role -> role.getName())
                                .collect(Collectors.toList());

                        return ResponseEntity.ok(new JwtResponse(newJwt,
                                user.getId(),
                                user.getUsername(),
                                user.getEmail(),
                                roles));
                    }
                }

                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid or expired token"));

            } catch (Exception e) {
                log.error("Token refresh failed", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Token refresh failed"));
            }
        }

        /**
         * Logout endpoint
         */
        @PostMapping("/signout")
        public ResponseEntity<?> logoutUser() {
            try {
                // Clear security context
                SecurityContextHolder.clearContext();

                // In a real implementation, you might want to blacklist the JWT token
                // or remove it from a token store

                return ResponseEntity.ok(new SuccessResponse("User logged out successfully!"));

            } catch (Exception e) {
                log.error("Logout failed", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Logout failed"));
            }
        }

        /**
         * Get current user info
         */
        @GetMapping("/me")
        public ResponseEntity<?> getCurrentUser() {
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication != null && authentication.isAuthenticated()) {
                    UserService.UserPrincipal userPrincipal = (UserService.UserPrincipal) authentication.getPrincipal();
                    User user = userService.getUserById(userPrincipal.getId());

                    return ResponseEntity.ok(user);
                }

                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("User not authenticated"));

            } catch (Exception e) {
                log.error("Get current user failed", e);
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Failed to get current user"));
            }
        }

        /**
         * Check if username is available
         */
        @GetMapping("/check-username")
        public ResponseEntity<?> checkUsername(@RequestParam String username) {
            boolean exists = userService.existsByUsername(username);
            return ResponseEntity.ok(new UsernameCheckResponse(!exists));
        }

        /**
         * Check if email is available
         */
        @GetMapping("/check-email")
        public ResponseEntity<?> checkEmail(@RequestParam String email) {
            boolean exists = userService.existsByEmail(email);
            return ResponseEntity.ok(new EmailCheckResponse(!exists));
        }

        // Response DTOs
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

        public static class SuccessResponse {
            private String message;

            public SuccessResponse(String message) {
                this.message = message;
            }

            public String getMessage() {
                return message;
            }

            public void setMessage(String message) {
                this.message = message;
            }
        }

        public static class UsernameCheckResponse {
            private boolean available;

            public UsernameCheckResponse(boolean available) {
                this.available = available;
            }

            public boolean isAvailable() {
                return available;
            }

            public void setAvailable(boolean available) {
                this.available = available;
            }
        }

        public static class EmailCheckResponse {
            private boolean available;

            public EmailCheckResponse(boolean available) {
                this.available = available;
            }

            public boolean isAvailable() {
                return available;
            }

            public void setAvailable(boolean available) {
                this.available = available;
            }
        }
}