package com.smarthealth.repository;

import com.smarthealth.entity.Symptom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Symptom entity
 * 
 * Provides data access methods for medical symptoms
 * 
 * @author Smart Health Team
 */
@Repository
public interface SymptomRepository extends JpaRepository<Symptom, Long> {

    /**
     * Find all active symptoms
     */
    List<Symptom> findByIsActiveTrue();

    /**
     * Find symptoms by category
     */
    List<Symptom> findByCategoryAndIsActiveTrue(String category);

    /**
     * Find symptoms by severity
     */
    List<Symptom> findBySeverityAndIsActiveTrue(Symptom.SymptomSeverity severity);

    /**
     * Find symptoms by name containing
     */
    List<Symptom> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);
}
