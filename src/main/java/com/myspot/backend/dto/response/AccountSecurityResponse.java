package com.myspot.backend.dto.response;


import com.myspot.backend.entities.Customer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountSecurityResponse {
    
    // Verification status
    private Boolean emailVerified;
    private Boolean phoneVerified;
    private Boolean twoFactorEnabled;
    
    // Security settings
    private Boolean loginNotifications;
    private Boolean suspiciousActivityAlerts;
    
    // Account status
    private Boolean accountLocked;
    private LocalDateTime lockedUntil;
    private Integer failedLoginAttempts;
    
    // Password information
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate passwordLastChanged;
    
    private Integer passwordStrengthScore; // 1-100
    private Boolean passwordExpired;
    
    // Active sessions
    private Integer activeSessions;
    private String currentSessionId;
    
    // Security events
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastSecurityEvent;
    
    private String lastSecurityEventType;
    private String lastKnownLocation;
}