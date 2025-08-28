package com.myspot.backend.dto.request;

import com.myspot.backend.entities.Customer;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Customer Registration Request DTO
 * 
 * Contains all required data for customer registration with comprehensive validation
 * 
 * @author MySpot Development Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRegistrationRequest {
    
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "Full name contains invalid characters")
    private String fullName;
    
    @NotBlank(message = "Email address is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 150, message = "Email address must not exceed 150 characters")
    private String emailAddress;
    
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid mobile number")
    private String mobileNumber;
    
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    @NotNull(message = "Gender is required")
    private Customer.Gender gender;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
             message = "Password must contain at least one uppercase letter, one lowercase letter, one number and one special character")
    private String password;
    
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;
    
    @NotNull(message = "Terms and conditions must be accepted")
    @AssertTrue(message = "You must accept the terms and conditions to register")
    private Boolean acceptTerms;
    
    // Optional profile information
    @Size(max = 50, message = "City name must not exceed 50 characters")
    private String city;
    
    @Size(max = 50, message = "State name must not exceed 50 characters")
    private String state;
    
    @Size(max = 50, message = "Country name must not exceed 50 characters")
    private String country;
    
    @Size(max = 10, message = "Preferred language code must not exceed 10 characters")
    private String preferredLanguage = "en";
    
    private Boolean marketingConsent = false;
    
    // Emergency contact (optional)
    @Size(max = 100, message = "Emergency contact name must not exceed 100 characters")
    private String emergencyContactName;
    
    @Pattern(regexp = "^[+]?[0-9]{10,15}$|^$", message = "Please provide a valid emergency contact number")
    private String emergencyContactNumber;
    
    /**
     * Custom validation method to check password confirmation
     */
    @AssertTrue(message = "Password and confirm password must match")
    private boolean isPasswordConfirmed() {
        if (password == null || confirmPassword == null) {
            return true; // Let @NotBlank handle null validation
        }
        return password.equals(confirmPassword);
    }
    
    /**
     * Custom validation method to check age requirement
     */
    @AssertTrue(message = "You must be at least 18 years old to register")
    private boolean isAgeValid() {
        if (dateOfBirth == null) {
            return true; // Let @NotNull handle null validation
        }
        return LocalDate.now().minusYears(18).isAfter(dateOfBirth) || 
               LocalDate.now().minusYears(18).isEqual(dateOfBirth);
    }
}



/**
 * Resend OTP Request DTO
 */


/**
 * Forgot Password Request DTO
 */


/**
 * Reset Password Request DTO
 */

/**
 * Refresh Token Request DTO
 */

/**
 * Email Verification Request DTO
 */


/**
 * Change Password Request DTO
 */

/**
 * Update Profile Request DTO
 */
