package com.myspot.backend.dto.response;


import com.myspot.backend.entities.Customer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
public class CustomerProfileResponse {
    
    private Long customerId;
    private String fullName;
    private String emailAddress;
    private String mobileNumber;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;
    
    private Customer.Gender gender;
    private String profilePictureUrl;
    
    // Status information
    private Boolean emailVerified;
    private Boolean phoneVerified;
    private Boolean isActive;
    private Boolean profileComplete;
    
    // Location information
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String pincode;
    
    // Preferences
    private String preferredLanguage;
    private Boolean marketingConsent;
    
    // Emergency contact
    private String emergencyContactName;
    private String emergencyContactNumber;
    
    // Verification documents
    private String idProofType;
    private Boolean idProofVerified;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLogin;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // Statistics
    private Integer totalBookings;
    private Integer completedBookings;
    private Double averageRating;
    
    /**
     * Calculate profile completion percentage
     */
    public Integer getProfileCompletionPercentage() {
        int totalFields = 12;
        int completedFields = 0;
        
        if (fullName != null && !fullName.trim().isEmpty()) completedFields++;
        if (emailAddress != null && !emailAddress.trim().isEmpty()) completedFields++;
        if (mobileNumber != null && !mobileNumber.trim().isEmpty()) completedFields++;
        if (dateOfBirth != null) completedFields++;
        if (gender != null) completedFields++;
        if (city != null && !city.trim().isEmpty()) completedFields++;
        if (state != null && !state.trim().isEmpty()) completedFields++;
        if (country != null && !country.trim().isEmpty()) completedFields++;
        if (emergencyContactName != null && !emergencyContactName.trim().isEmpty()) completedFields++;
        if (emergencyContactNumber != null && !emergencyContactNumber.trim().isEmpty()) completedFields++;
        if (idProofType != null && !idProofType.trim().isEmpty()) completedFields++;
        if (profilePictureUrl != null && !profilePictureUrl.trim().isEmpty()) completedFields++;
        
        return (completedFields * 100) / totalFields;
    }
}
