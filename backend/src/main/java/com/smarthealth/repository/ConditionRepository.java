package com.smarthealth.repository;

import com.smarthealth.entity.Condition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Condition entity
 * 
 * Provides data access methods for medical conditions
 * 
 * @author Smart Health Team
 */
@Repository
public interface ConditionRepository extends JpaRepository<Condition, Long> {

    /**
     * Find all active conditions
     */
    List<Condition> findByIsActiveTrue();

    /**
     * Find conditions by category
     */
    List<Condition> findByCategoryAndIsActiveTrue(String category);

    /**
     * Find conditions by severity
     */
    List<Condition> findBySeverityAndIsActiveTrue(Condition.ConditionSeverity severity);

    /**
     * Find conditions by name containing
     */
    List<Condition> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);
}
