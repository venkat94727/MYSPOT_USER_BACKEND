package com.myspot.backend.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Customer Entity
 * 
 * Represents a customer/user in the MySpot platform
 * Contains all customer-related information including authentication,
 * personal details, verification status, and OTP management.
 * 
 * @author MySpot Development Team
 * @version 1.0.0
 */
@Entity
@Table(name = "customers", 
       indexes = {
           @Index(name = "idx_customer_email", columnList = "email_address"),
           @Index(name = "idx_customer_mobile", columnList = "mobile_number"),
           @Index(name = "idx_customer_active", columnList = "is_active"),
           @Index(name = "idx_customer_verified", columnList = "email_verified")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"passwordHash", "emailOtp", "phoneOtp"})
@EqualsAndHashCode(of = {"customerId", "emailAddress"})
public class Customer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long customerId;
    
    // Basic Information
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
    
    @Column(name = "email_address", nullable = false, unique = true, length = 150)
    private String emailAddress;
    
    @Column(name = "mobile_number", nullable = false, unique = true, length = 20)
    private String mobileNumber;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "profile_picture_url", length = 500)
    private String profilePictureUrl;
    
    // Authentication & Status Fields
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Builder.Default
    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;
    
    @Builder.Default
    @Column(name = "phone_verified", nullable = false)
    private Boolean phoneVerified = false;
    
    // Address Details
    @Column(name = "address_line1", length = 200)
    private String addressLine1;
    
    @Column(name = "address_line2", length = 200)
    private String addressLine2;
    
    @Column(name = "city", length = 50)
    private String city;
    
    @Column(name = "state", length = 50)
    private String state;
    
    @Column(name = "country", length = 50)
    private String country;
    
    @Column(name = "pincode", length = 10)
    private String pincode;
    
    // Emergency Contact & Verification
    @Column(name = "emergency_contact_name", length = 100)
    private String emergencyContactName;
    
    @Column(name = "emergency_contact_number", length = 20)
    private String emergencyContactNumber;
    
    @Column(name = "id_proof_type", length = 50)
    private String idProofType;
    
    @Column(name = "id_proof_number", length = 50)
    private String idProofNumber;
    
    @Builder.Default
    @Column(name = "preferred_language", length = 10)
    private String preferredLanguage = "en";
    
    @Builder.Default
    @Column(name = "marketing_consent", nullable = false)
    private Boolean marketingConsent = false;
    
    // OTP Management Fields
    @Column(name = "email_otp", length = 6)
    private String emailOtp;
    
    @Column(name = "phone_otp", length = 6)
    private String phoneOtp;
    
    @Column(name = "otp_expiry_time")
    private LocalDateTime otpExpiryTime;
    
    @Builder.Default
    @Column(name = "otp_attempts", nullable = false)
    private Integer otpAttempts = 0;
    
    @Column(name = "last_login")
    private LocalDateTime lastLogin;
    
    @Column(name = "password_reset_token", length = 255)
    private String passwordResetToken;
    
    @Column(name = "password_reset_expiry")
    private LocalDateTime passwordResetExpiry;
    
    @Column(name = "last_otp_request")
    private LocalDateTime lastOtpRequest;
    
    @Builder.Default
    @Column(name = "login_attempts", nullable = false)
    private Integer loginAttempts = 0;
    
    @Column(name = "account_locked_until")
    private LocalDateTime accountLockedUntil;
    
    // Version for optimistic locking
    @Version
    private Long version;
    
    /**
     * Gender enumeration
     */
    public enum Gender {
        MALE("Male"),
        FEMALE("Female"), 
        OTHER("Other");
        
        private final String displayName;
        
        Gender(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    /**
     * Check if account is locked
     */
    public boolean isAccountLocked() {
        return accountLockedUntil != null && LocalDateTime.now().isBefore(accountLockedUntil);
    }
    
    /**
     * Check if OTP is expired
     */
    public boolean isOtpExpired() {
        return otpExpiryTime == null || LocalDateTime.now().isAfter(otpExpiryTime);
    }
    
    /**
     * Check if password reset token is expired
     */
    public boolean isPasswordResetTokenExpired() {
        return passwordResetExpiry == null || LocalDateTime.now().isAfter(passwordResetExpiry);
    }
    
    /**
     * Reset OTP attempts
     */
    public void resetOtpAttempts() {
        this.otpAttempts = 0;
    }
    
    /**
     * Increment OTP attempts
     */
    public void incrementOtpAttempts() {
        this.otpAttempts = (this.otpAttempts == null) ? 1 : this.otpAttempts + 1;
    }
    
    /**
     * Reset login attempts
     */
    public void resetLoginAttempts() {
        this.loginAttempts = 0;
        this.accountLockedUntil = null;
    }
    
    /**
     * Increment login attempts
     */
    public void incrementLoginAttempts() {
        this.loginAttempts = (this.loginAttempts == null) ? 1 : this.loginAttempts + 1;
        
        // Lock account after 5 failed attempts for 30 minutes
        if (this.loginAttempts >= 5) {
            this.accountLockedUntil = LocalDateTime.now().plusMinutes(30);
        }
    }
}