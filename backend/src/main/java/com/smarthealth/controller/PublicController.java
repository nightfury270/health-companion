package com.smarthealth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.smarthealth.dto.request.LoginRequest;
import com.smarthealth.dto.request.SignupRequest;
import com.smarthealth.dto.response.JwtResponse;
import com.smarthealth.dto.response.MessageResponse;
import com.smarthealth.entity.Role;
import com.smarthealth.entity.User;
import com.smarthealth.repository.RoleRepository;
import com.smarthealth.repository.UserRepository;
import com.smarthealth.security.JwtUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.HashSet;
import java.util.Set;

/**
 * Public controller for authentication endpoints
 * 
 * @author Smart Health Team
 */

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "*", maxAge = 3600)
    @PostMapping("/login")
    @PostMapping("/signup")
    @GetMapping("/check-username")
    @GetMapping("/check-email")
public class PublicController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final boolean exists;
    private final boolean exists;

    // Constructor
    public PublicController(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils, boolean exists, boolean exists) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.exists = exists;
        this.exists = exists;
    }

    private final UserRepository userRepository;
        private final RoleRepository roleRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtUtils jwtUtils;

        /**
         * Login endpoint
         */
        @PostMapping("/login")
        public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
            try {
                log.info("Login attempt for username: {}", loginRequest.getUsername());

                // Find user by username or email
                User user = userRepository.findByUsername(loginRequest.getUsername())
                        .orElse(userRepository.findByEmail(loginRequest.getUsername()).orElse(null));

                if (user == null) {
                    log.warn("Login failed: User not found - {}", loginRequest.getUsername());
                    return ResponseEntity.badRequest()
                            .body(new MessageResponse("Invalid username or password"));
                }

                if (!user.getIsActive()) {
                    log.warn("Login failed: User account disabled - {}", loginRequest.getUsername());
                    return ResponseEntity.badRequest()
                            .body(new MessageResponse("Account is disabled"));
                }

                // Check password
                if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                    log.warn("Login failed: Invalid password for user - {}", loginRequest.getUsername());
                    return ResponseEntity.badRequest()
                            .body(new MessageResponse("Invalid username or password"));
                }

                // Generate JWT token
                String jwt = jwtUtils.generateJwtToken(user);

                // Get user roles
                Set<String> roles = new HashSet<>();
                user.getRoles().forEach(role -> roles.add(role.getName()));

                log.info("Login successful for user: {}", loginRequest.getUsername());

                return ResponseEntity.ok(new JwtResponse(
                        jwt,
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        roles.stream().toList()
                ));

            } catch (Exception e) {
                log.error("Login error for user: {}", loginRequest.getUsername(), e);
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Login failed: " + e.getMessage()));
            }
        }

        /**
         * Signup endpoint
         */
        @PostMapping("/signup")
        public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest signupRequest) {
            try {
                log.info("Signup attempt for username: {}", signupRequest.getUsername());

                // Check if username already exists
                if (userRepository.existsByUsername(signupRequest.getUsername())) {
                    return ResponseEntity.badRequest()
                            .body(new MessageResponse("Username is already taken"));
                }

                // Check if email already exists
                if (userRepository.existsByEmail(signupRequest.getEmail())) {
                    return ResponseEntity.badRequest()
                            .body(new MessageResponse("Email is already in use"));
                }

                // Create new user
                User user = new User();
                user.setUsername(signupRequest.getUsername());
                user.setEmail(signupRequest.getEmail());
                user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
                user.setFirstName(signupRequest.getFirstName());
                user.setLastName(signupRequest.getLastName());
                user.setPhoneNumber(signupRequest.getPhoneNumber());
                user.setGender(signupRequest.getGender());
                user.setAge(signupRequest.getAge());
                user.setAddress(signupRequest.getAddress());
                user.setIsActive(true);

                // Set default role
                Set<Role> roles = new HashSet<>();
                Role userRole = roleRepository.findByName("ROLE_USER")
                        .orElseThrow(() -> new RuntimeException("Role not found: ROLE_USER"));
                roles.add(userRole);
                user.setRoles(roles);

                // Save user
                User savedUser = userRepository.save(user);

                log.info("Signup successful for user: {}", signupRequest.getUsername());

                return ResponseEntity.ok(new MessageResponse("User registered successfully!"));

            } catch (Exception e) {
                log.error("Signup error for user: {}", signupRequest.getUsername(), e);
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Signup failed: " + e.getMessage()));
            }
        }

        /**
         * Check username availability
         */
        @GetMapping("/check-username")
        public ResponseEntity<?> checkUsername(@RequestParam String username) {
            boolean exists = userRepository.existsByUsername(username);
            return ResponseEntity.ok(new UsernameCheckResponse(exists));
        }

        /**
         * Check email availability
         */
        @GetMapping("/check-email")
        public ResponseEntity<?> checkEmail(@RequestParam String email) {
            boolean exists = userRepository.existsByEmail(email);
            return ResponseEntity.ok(new EmailCheckResponse(exists));
        }

        // Response DTOs
        public static class UsernameCheckResponse {
            private boolean exists;

            public UsernameCheckResponse(boolean exists) {
                this.exists = exists;
            }

            public boolean isExists() { return exists; }
            public void setExists(boolean exists) { this.exists = exists; }
        }

        public static class EmailCheckResponse {
            private boolean exists;

            public EmailCheckResponse(boolean exists) {
                this.exists = exists;
            }

            public boolean isExists() { return exists; }
            public void setExists(boolean exists) { this.exists = exists; }
        }
}