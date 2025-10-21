package com.smarthealth.repository;

import com.smarthealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity
 * 
 * Provides data access methods for user management
 * 
 * @author Smart Health Team
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find users by status
     */
    List<User> findByStatus(User.UserStatus status);

    /**
     * Find active users
     */
    @Query("SELECT u FROM User u WHERE u.status = 'ACTIVE'")
    List<User> findActiveUsers();

    /**
     * Find users by role
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    /**
     * Find users near a location
     */
    @Query("SELECT u FROM User u WHERE u.latitude IS NOT NULL AND u.longitude IS NOT NULL " +
           "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(u.latitude)) * " +
           "cos(radians(u.longitude) - radians(:longitude)) + " +
           "sin(radians(:latitude)) * sin(radians(u.latitude)))) <= :radius")
    List<User> findUsersNearLocation(@Param("latitude") Double latitude, 
                                   @Param("longitude") Double longitude, 
                                   @Param("radius") Double radius);

    /**
     * Find users with verified email
     */
    List<User> findByEmailVerifiedTrue();

    /**
     * Find users with verified phone
     */
    List<User> findByPhoneVerifiedTrue();

    /**
     * Find users who haven't logged in recently
     */
    @Query("SELECT u FROM User u WHERE u.lastLogin < :cutoffDate OR u.lastLogin IS NULL")
    List<User> findInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Count users by status
     */
    long countByStatus(User.UserStatus status);

    /**
     * Find users created after a specific date
     */
    List<User> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Find users with emergency contacts
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.emergencyContacts ec WHERE ec.isActive = true")
    List<User> findUsersWithActiveEmergencyContacts();

    /**
     * Find users by age range
     */
    @Query("SELECT u FROM User u WHERE u.age BETWEEN :minAge AND :maxAge")
    List<User> findByAgeRange(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge);

    /**
     * Find users by gender
     */
    List<User> findByGender(User.Gender gender);

    /**
     * Search users by name
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(u.username) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> searchByName(@Param("name") String name);

    /**
     * Find users with location data
     */
    @Query("SELECT u FROM User u WHERE u.latitude IS NOT NULL AND u.longitude IS NOT NULL")
    List<User> findUsersWithLocation();

    /**
     * Find users who need health reminders
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.medications m WHERE m.reminderEnabled = true " +
           "AND m.status = 'ACTIVE' AND u.status = 'ACTIVE'")
    List<User> findUsersNeedingHealthReminders();

    /**
     * Find users with recent health records
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.healthRecords hr WHERE hr.createdAt >= :since")
    List<User> findUsersWithRecentHealthRecords(@Param("since") LocalDateTime since);
}
