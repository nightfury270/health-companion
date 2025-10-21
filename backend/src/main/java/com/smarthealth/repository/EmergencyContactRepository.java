package com.smarthealth.repository;

import com.smarthealth.entity.EmergencyContact;
import com.smarthealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for EmergencyContact entity
 * 
 * Provides data access methods for emergency contact management
 * 
 * @author Smart Health Team
 */
@Repository
public interface EmergencyContactRepository extends JpaRepository<EmergencyContact, Long> {

    /**
     * Find emergency contacts by user
     */
    List<EmergencyContact> findByUser(User user);

    /**
     * Find active emergency contacts by user
     */
    @Query("SELECT ec FROM EmergencyContact ec WHERE ec.user = :user AND ec.isActive = true")
    List<EmergencyContact> findActiveContactsByUser(@Param("user") User user);

    /**
     * Find emergency contacts by priority
     */
    List<EmergencyContact> findByPriority(EmergencyContact.ContactPriority priority);

    /**
     * Find emergency contacts by relationship type
     */
    List<EmergencyContact> findByRelationship(EmergencyContact.RelationshipType relationship);

    /**
     * Find contacts that can receive SMS
     */
    @Query("SELECT ec FROM EmergencyContact ec WHERE ec.user = :user AND ec.isActive = true AND ec.smsEnabled = true")
    List<EmergencyContact> findContactsForSMS(@Param("user") User user);

    /**
     * Find contacts that can receive email
     */
    @Query("SELECT ec FROM EmergencyContact ec WHERE ec.user = :user AND ec.isActive = true AND ec.emailEnabled = true")
    List<EmergencyContact> findContactsForEmail(@Param("user") User user);

    /**
     * Find contacts that can receive calls
     */
    @Query("SELECT ec FROM EmergencyContact ec WHERE ec.user = :user AND ec.isActive = true AND ec.callEnabled = true")
    List<EmergencyContact> findContactsForCall(@Param("user") User user);

    /**
     * Find primary emergency contacts
     */
    @Query("SELECT ec FROM EmergencyContact ec WHERE ec.user = :user AND ec.isActive = true AND ec.priority = 'PRIMARY'")
    List<EmergencyContact> findPrimaryContacts(@Param("user") User user);

    /**
     * Count emergency contacts by user
     */
    long countByUser(User user);

    /**
     * Find contacts by phone number
     */
    List<EmergencyContact> findByPhoneNumber(String phoneNumber);

    /**
     * Find contacts by email
     */
    List<EmergencyContact> findByEmail(String email);
}
