package com.myspot.backend.repositories;

import com.myspot.backend.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Customer Repository
 * 
 * Data access layer for Customer entity with optimized queries
 * and transaction management for all customer-related operations.
 * 
 * @author MySpot Development Team
 * @version 1.0.0
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // ============ BASIC FINDER METHODS ============
    
    /**
     * Find customer by email address
     */
    Optional<Customer> findByEmailAddress(String emailAddress);
    
    /**
     * Find customer by mobile number
     */
    Optional<Customer> findByMobileNumber(String mobileNumber);
    
    /**
     * Find active customer by email
     */
    Optional<Customer> findByEmailAddressAndIsActiveTrue(String emailAddress);
    
    /**
     * Find active customer by mobile number
     */
    Optional<Customer> findByMobileNumberAndIsActiveTrue(String mobileNumber);
    
    /**
     * Check if email exists
     */
    boolean existsByEmailAddress(String emailAddress);
    
    /**
     * Check if mobile number exists
     */
    boolean existsByMobileNumber(String mobileNumber);
    
    /**
     * Check if active email exists (excluding specific customer)
     */
    @Query("SELECT COUNT(c) > 0 FROM Customer c WHERE c.emailAddress = :email AND c.isActive = true AND c.customerId != :customerId")
    boolean existsByEmailAddressAndIsActiveTrueAndCustomerIdNot(@Param("email") String emailAddress, @Param("customerId") Long customerId);
    
    /**
     * Check if active mobile exists (excluding specific customer)
     */
    @Query("SELECT COUNT(c) > 0 FROM Customer c WHERE c.mobileNumber = :mobile AND c.isActive = true AND c.customerId != :customerId")
    boolean existsByMobileNumberAndIsActiveTrueAndCustomerIdNot(@Param("mobile") String mobileNumber, @Param("customerId") Long customerId);
    
    // ============ VERIFICATION METHODS ============
    
    /**
     * Mark email as verified
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.emailVerified = true, c.updatedAt = CURRENT_TIMESTAMP WHERE c.emailAddress = :emailAddress")
    int markEmailAsVerified(@Param("emailAddress") String emailAddress);
    
    /**
     * Mark phone as verified
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.phoneVerified = true, c.updatedAt = CURRENT_TIMESTAMP WHERE c.mobileNumber = :mobileNumber")
    int markPhoneAsVerified(@Param("mobileNumber") String mobileNumber);
    
    /**
     * Update last login time
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.lastLogin = :loginTime, c.updatedAt = CURRENT_TIMESTAMP WHERE c.customerId = :customerId")
    int updateLastLogin(@Param("customerId") Long customerId, @Param("loginTime") LocalDateTime loginTime);
    
    // ============ OTP MANAGEMENT METHODS ============
    
    /**
     * Set email OTP with expiry
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.emailOtp = :otp, c.otpExpiryTime = :expiryTime, c.otpAttempts = 0, c.lastOtpRequest = CURRENT_TIMESTAMP, c.updatedAt = CURRENT_TIMESTAMP WHERE c.emailAddress = :emailAddress")
    int setEmailOtp(@Param("emailAddress") String emailAddress, @Param("otp") String otp, @Param("expiryTime") LocalDateTime expiryTime);
    
    /**
     * Set phone OTP with expiry
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.phoneOtp = :otp, c.otpExpiryTime = :expiryTime, c.otpAttempts = 0, c.lastOtpRequest = CURRENT_TIMESTAMP, c.updatedAt = CURRENT_TIMESTAMP WHERE c.mobileNumber = :mobileNumber")
    int setPhoneOtp(@Param("mobileNumber") String mobileNumber, @Param("otp") String otp, @Param("expiryTime") LocalDateTime expiryTime);
    
    /**
     * Increment OTP attempts
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.otpAttempts = c.otpAttempts + 1, c.updatedAt = CURRENT_TIMESTAMP WHERE c.emailAddress = :emailAddress")
    int incrementOtpAttempts(@Param("emailAddress") String emailAddress);
    
    /**
     * Clear OTP data after successful verification
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.emailOtp = NULL, c.phoneOtp = NULL, c.otpExpiryTime = NULL, c.otpAttempts = 0, c.updatedAt = CURRENT_TIMESTAMP WHERE c.emailAddress = :emailAddress")
    int clearOtpData(@Param("emailAddress") String emailAddress);
    
    // ============ LOGIN ATTEMPT MANAGEMENT ============
    
    /**
     * Increment login attempts and lock account if necessary
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.loginAttempts = c.loginAttempts + 1, c.accountLockedUntil = CASE WHEN c.loginAttempts >= 4 THEN :lockUntil ELSE c.accountLockedUntil END, c.updatedAt = CURRENT_TIMESTAMP WHERE c.emailAddress = :emailAddress")
    int incrementLoginAttempts(@Param("emailAddress") String emailAddress, @Param("lockUntil") LocalDateTime lockUntil);
    
    /**
     * Reset login attempts and unlock account
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.loginAttempts = 0, c.accountLockedUntil = NULL, c.updatedAt = CURRENT_TIMESTAMP WHERE c.emailAddress = :emailAddress")
    int resetLoginAttempts(@Param("emailAddress") String emailAddress);
    
    // ============ PASSWORD MANAGEMENT ============
    
    /**
     * Set password reset token
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.passwordResetToken = :token, c.passwordResetExpiry = :expiry, c.updatedAt = CURRENT_TIMESTAMP WHERE c.emailAddress = :emailAddress")
    int setPasswordResetToken(@Param("emailAddress") String emailAddress, @Param("token") String token, @Param("expiry") LocalDateTime expiry);
    
    /**
     * Find customer by password reset token
     */
    @Query("SELECT c FROM Customer c WHERE c.passwordResetToken = :token AND c.passwordResetExpiry > CURRENT_TIMESTAMP AND c.isActive = true")
    Optional<Customer> findByValidPasswordResetToken(@Param("token") String token);
    
    /**
     * Clear password reset token after use
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.passwordResetToken = NULL, c.passwordResetExpiry = NULL, c.updatedAt = CURRENT_TIMESTAMP WHERE c.customerId = :customerId")
    int clearPasswordResetToken(@Param("customerId") Long customerId);
    
    /**
     * Update password
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.passwordHash = :passwordHash, c.updatedAt = CURRENT_TIMESTAMP WHERE c.customerId = :customerId")
    int updatePassword(@Param("customerId") Long customerId, @Param("passwordHash") String passwordHash);
    
    // ============ ACCOUNT STATUS MANAGEMENT ============
    
    /**
     * Activate customer account
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.isActive = true, c.updatedAt = CURRENT_TIMESTAMP WHERE c.customerId = :customerId")
    int activateCustomer(@Param("customerId") Long customerId);
    
    /**
     * Deactivate customer account
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.isActive = false, c.updatedAt = CURRENT_TIMESTAMP WHERE c.customerId = :customerId")
    int deactivateCustomer(@Param("customerId") Long customerId);
    
    // ============ SEARCH AND ANALYTICS METHODS ============
    
    /**
     * Find customers by city for analytics
     */
    @Query("SELECT c FROM Customer c WHERE c.city = :city AND c.isActive = true ORDER BY c.createdAt DESC")
    List<Customer> findActiveCustomersByCity(@Param("city") String city);
    
    /**
     * Count active customers
     */
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.isActive = true")
    long countActiveCustomers();
    
    /**
     * Count verified customers
     */
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.emailVerified = true AND c.isActive = true")
    long countVerifiedCustomers();
    
    /**
     * Find recently registered customers
     */
    @Query("SELECT c FROM Customer c WHERE c.createdAt >= :fromDate AND c.isActive = true ORDER BY c.createdAt DESC")
    List<Customer> findRecentCustomers(@Param("fromDate") LocalDateTime fromDate);
    
    /**
     * Find customers with incomplete profiles
     */
    @Query("SELECT c FROM Customer c WHERE c.isActive = true AND (c.city IS NULL OR c.dateOfBirth IS NULL OR c.gender IS NULL)")
    List<Customer> findCustomersWithIncompleteProfiles();
    
    /**
     * Find locked accounts that should be unlocked
     */
    @Query("SELECT c FROM Customer c WHERE c.accountLockedUntil IS NOT NULL AND c.accountLockedUntil <= CURRENT_TIMESTAMP")
    List<Customer> findAccountsToUnlock();
    
    /**
     * Clean up expired OTPs
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.emailOtp = NULL, c.phoneOtp = NULL, c.otpExpiryTime = NULL WHERE c.otpExpiryTime IS NOT NULL AND c.otpExpiryTime <= CURRENT_TIMESTAMP")
    int cleanupExpiredOtps();
    
    /**
     * Clean up expired password reset tokens
     */
    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.passwordResetToken = NULL, c.passwordResetExpiry = NULL WHERE c.passwordResetExpiry IS NOT NULL AND c.passwordResetExpiry <= CURRENT_TIMESTAMP")
    int cleanupExpiredPasswordResetTokens();
    
    // ============ CUSTOM PROJECTIONS FOR PERFORMANCE ============
    
    /**
     * Get customer basic info for authentication (projection)
     */
    @Query("SELECT c.customerId, c.emailAddress, c.passwordHash, c.isActive, c.emailVerified, c.accountLockedUntil, c.loginAttempts FROM Customer c WHERE c.emailAddress = :emailAddress")
    Optional<CustomerAuthInfo> findAuthInfoByEmail(@Param("emailAddress") String emailAddress);
    
    /**
     * Get customer profile summary (projection)
     */
    @Query("SELECT c.customerId, c.fullName, c.emailAddress, c.mobileNumber, c.profilePictureUrl, c.emailVerified, c.phoneVerified, c.city, c.state FROM Customer c WHERE c.customerId = :customerId AND c.isActive = true")
    Optional<CustomerProfileSummary> findProfileSummaryById(@Param("customerId") Long customerId);
    
    /**
     * Customer authentication info projection
     */
    interface CustomerAuthInfo {
        Long getCustomerId();
        String getEmailAddress();
        String getPasswordHash();
        Boolean getIsActive();
        Boolean getEmailVerified();
        LocalDateTime getAccountLockedUntil();
        Integer getLoginAttempts();
    }
    
    /**
     * Customer profile summary projection
     */
    interface CustomerProfileSummary {
        Long getCustomerId();
        String getFullName();
        String getEmailAddress();
        String getMobileNumber();
        String getProfilePictureUrl();
        Boolean getEmailVerified();
        Boolean getPhoneVerified();
        String getCity();
        String getState();
    }
}