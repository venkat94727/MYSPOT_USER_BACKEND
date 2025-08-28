package com.myspot.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * OTP Response DTO - PUBLIC VERSION
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpResponse {
    
    private String message;
    private String otpType;
    private String sentTo; // Masked email/phone
    private Integer expiryMinutes;
    private Integer remainingAttempts;
    private Integer remainingRequests;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sentAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiresAt;
    
    private Boolean canResend;
    private Integer resendAvailableIn; // seconds until next resend allowed
}