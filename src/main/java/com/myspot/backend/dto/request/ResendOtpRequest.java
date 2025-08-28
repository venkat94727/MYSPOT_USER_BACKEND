package com.myspot.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResendOtpRequest {
    
    @NotBlank(message = "Email address is required")
    @Email(message = "Please provide a valid email address")
    private String emailAddress;
    
    @NotBlank(message = "OTP type is required")
    @Pattern(regexp = "^(EMAIL_VERIFICATION|LOGIN_VERIFICATION|PASSWORD_RESET)$", 
             message = "Invalid OTP type")
    private String otpType;
    
    private String reason; // Optional reason for resend
}