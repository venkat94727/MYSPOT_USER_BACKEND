package com.myspot.backend.dto.request;

import java.time.LocalDate;

import com.myspot.backend.entities.Customer;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;
    
    @Pattern(regexp = "^[+]?[0-9]{10,15}$|^$", message = "Please provide a valid mobile number")
    private String mobileNumber;
    
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    private Customer.Gender gender;
    
    @Size(max = 200, message = "Address line 1 must not exceed 200 characters")
    private String addressLine1;
    
    @Size(max = 200, message = "Address line 2 must not exceed 200 characters")
    private String addressLine2;
    
    @Size(max = 50, message = "City name must not exceed 50 characters")
    private String city;
    
    @Size(max = 50, message = "State name must not exceed 50 characters")
    private String state;
    
    @Size(max = 50, message = "Country name must not exceed 50 characters")
    private String country;
    
    @Size(max = 10, message = "Pincode must not exceed 10 characters")
    private String pincode;
    
    @Size(max = 100, message = "Emergency contact name must not exceed 100 characters")
    private String emergencyContactName;
    
    @Pattern(regexp = "^[+]?[0-9]{10,15}$|^$", message = "Please provide a valid emergency contact number")
    private String emergencyContactNumber;
    
    @Size(max = 50, message = "ID proof type must not exceed 50 characters")
    private String idProofType;
    
    @Size(max = 50, message = "ID proof number must not exceed 50 characters")
    private String idProofNumber;
    
    @Size(max = 10, message = "Preferred language code must not exceed 10 characters")
    private String preferredLanguage;
    
    private Boolean marketingConsent;
}