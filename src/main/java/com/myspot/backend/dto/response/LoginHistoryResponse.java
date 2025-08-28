package com.myspot.backend.dto.response;

import com.myspot.backend.entities.Customer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
public class LoginHistoryResponse {
    
    private Long loginId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;
    
    private String ipAddress;
    private String userAgent;
    private String deviceType; // WEB, MOBILE, TABLET
    private String operatingSystem;
    private String browser;
    private String location; // City, Country
    private Boolean successful;
    private String failureReason;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime logoutTime;
    
    private Long sessionDuration; // in minutes
}

