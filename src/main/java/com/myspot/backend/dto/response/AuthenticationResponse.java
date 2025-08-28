package com.myspot.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Authentication Response DTO - PUBLIC VERSION
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationResponse {
    
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresIn; // Token expiration in seconds
    private Long refreshExpiresIn; // Refresh token expiration in seconds
    
    private CustomerProfileResponse customer;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;
    
    private String message;
    private Boolean emailVerified;
    private Boolean phoneVerified;
    private Boolean profileComplete;
    
    // Session information
    private String sessionId;
    private String deviceInfo;
    private String location;
}