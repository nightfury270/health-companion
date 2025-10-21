package com.smarthealth.repository;

import com.smarthealth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Role entity
 * 
 * Provides data access methods for role management
 * 
 * @author Smart Health Team
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Find role by name
     */
    Optional<Role> findByName(String name);

    /**
     * Check if role exists by name
     */
    boolean existsByName(String name);

    /**
     * Find active roles
     */
    java.util.List<Role> findByStatus(Role.RoleStatus status);
}
