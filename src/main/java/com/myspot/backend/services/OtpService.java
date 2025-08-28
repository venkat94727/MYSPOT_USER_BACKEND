package com.myspot.backend.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Professional OTP Service - FIXED VERSION
 * 
 * Handles OTP generation, validation, and rate limiting with security features:
 * - Cryptographically secure OTP generation
 * - Time-based expiration
 * - Rate limiting to prevent abuse
 * - Multiple OTP types support
 * 
 * @author MySpot Development Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService{
    
    @Value("${app.otp.expiration-minutes:5}")
    private int otpExpirationMinutes;
    
    @Value("${app.otp.max-attempts:3}")
    private int maxOtpAttempts;
    
    @Value("${app.otp.max-requests-per-hour:5}")
    private int maxRequestsPerHour;
    
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    
    // In production, use Redis for distributed rate limiting
    private final ConcurrentHashMap<String, RateLimitInfo> rateLimitMap = new ConcurrentHashMap<>();
    
    /**
     * Generate a cryptographically secure 6-digit OTP
     */
    public String generateOtp() {
        int otp = 100000 + SECURE_RANDOM.nextInt(900000);
        String otpString = String.valueOf(otp);
        log.info("Generated OTP for verification: {}", "*".repeat(otpString.length()));
        return otpString;
    }
    
    /**
     * Get OTP expiry time based on configuration
     */
    public LocalDateTime getOtpExpiryTime() {
        return LocalDateTime.now().plusMinutes(otpExpirationMinutes);
    }
    
    /**
     * Check if OTP is expired
     */
    public boolean isOtpExpired(LocalDateTime otpExpiryTime) {
        if (otpExpiryTime == null) {
            log.warn("OTP expiry time is null, considering as expired");
            return true;
        }
        
        boolean expired = LocalDateTime.now().isAfter(otpExpiryTime);
        if (expired) {
            log.warn("OTP has expired. Expiry time: {}, Current time: {}", 
                    otpExpiryTime, LocalDateTime.now());
        }
        
        return expired;
    }
    
    /**
     * Validate OTP with comprehensive checks
     */
    public OtpValidationResult validateOtp(String providedOtp, String storedOtp, 
                                          LocalDateTime expiryTime, int attempts) {
        
        if (providedOtp == null || providedOtp.trim().isEmpty()) {
            log.warn("OTP validation failed: Provided OTP is null or empty");
            return OtpValidationResult.builder()
                    .valid(false)
                    .errorMessage("OTP is required")
                    .errorCode("OTP_REQUIRED")
                    .build();
        }
        
        if (storedOtp == null || storedOtp.trim().isEmpty()) {
            log.warn("OTP validation failed: No OTP found in database");
            return OtpValidationResult.builder()
                    .valid(false)
                    .errorMessage("No OTP found. Please request a new one")
                    .errorCode("OTP_NOT_FOUND")
                    .build();
        }
        
        if (isOtpExpired(expiryTime)) {
            log.warn("OTP validation failed: OTP expired");
            return OtpValidationResult.builder()
                    .valid(false)
                    .errorMessage("OTP has expired. Please request a new one")
                    .errorCode("OTP_EXPIRED")
                    .build();
        }
        
        if (attempts >= maxOtpAttempts) {
            log.warn("OTP validation failed: Maximum attempts exceeded");
            return OtpValidationResult.builder()
                    .valid(false)
                    .errorMessage("Maximum OTP attempts exceeded. Please request a new one")
                    .errorCode("MAX_ATTEMPTS_EXCEEDED")
                    .build();
        }
        
        if (!providedOtp.equals(storedOtp)) {
            log.warn("OTP validation failed: OTP mismatch. Attempt: {}/{}", 
                    attempts + 1, maxOtpAttempts);
            return OtpValidationResult.builder()
                    .valid(false)
                    .errorMessage("Invalid OTP. Please check and try again")
                    .errorCode("INVALID_OTP")
                    .remainingAttempts(maxOtpAttempts - attempts - 1)
                    .build();
        }
        
        log.info("OTP validation successful");
        return OtpValidationResult.builder()
                .valid(true)
                .errorMessage(null)
                .errorCode(null)
                .build();
    }
    
    /**
     * Check if user can request new OTP (rate limiting)
     */
    @Cacheable(value = "otps", key = "#identifier")
    public boolean canRequestOtp(String identifier) {
        RateLimitInfo rateLimitInfo = rateLimitMap.get(identifier);
        LocalDateTime now = LocalDateTime.now();
        
        if (rateLimitInfo == null) {
            // First request
            rateLimitMap.put(identifier, RateLimitInfo.builder()
                    .requestCount(1)
                    .firstRequestTime(now)
                    .lastRequestTime(now)
                    .build());
            
            log.info("First OTP request allowed for identifier: {}", identifier);
            return true;
        }
        
        // Reset counter if more than an hour has passed
        if (rateLimitInfo.getFirstRequestTime().isBefore(now.minusHours(1))) {
            rateLimitMap.put(identifier, RateLimitInfo.builder()
                    .requestCount(1)
                    .firstRequestTime(now)
                    .lastRequestTime(now)
                    .build());
            
            log.info("Rate limit reset for identifier: {}", identifier);
            return true;
        }
        
        // Check if under rate limit
        if (rateLimitInfo.getRequestCount() >= maxRequestsPerHour) {
            log.warn("OTP request rate limit exceeded for identifier: {}. Count: {}", 
                    identifier, rateLimitInfo.getRequestCount());
            return false;
        }
        
        // Update request count
        rateLimitInfo.setRequestCount(rateLimitInfo.getRequestCount() + 1);
        rateLimitInfo.setLastRequestTime(now);
        
        log.info("OTP request allowed. Count: {}/{} for identifier: {}", 
                rateLimitInfo.getRequestCount(), maxRequestsPerHour, identifier);
        return true;
    }
    
    /**
     * Reset rate limit for identifier
     */
    @CacheEvict(value = "otps", key = "#identifier")
    public void resetRateLimit(String identifier) {
        rateLimitMap.remove(identifier);
        log.info("Rate limit reset for identifier: {}", identifier);
    }
    
    /**
     * Get remaining OTP requests for the hour
     */
    public int getRemainingRequests(String identifier) {
        RateLimitInfo rateLimitInfo = rateLimitMap.get(identifier);
        if (rateLimitInfo == null) {
            return maxRequestsPerHour;
        }
        
        // Reset if more than an hour has passed
        if (rateLimitInfo.getFirstRequestTime().isBefore(LocalDateTime.now().minusHours(1))) {
            rateLimitMap.remove(identifier);
            return maxRequestsPerHour;
        }
        
        return Math.max(0, maxRequestsPerHour - rateLimitInfo.getRequestCount());
    }
    
    /**
     * Clean up expired rate limit entries (should be called by scheduled task)
     * FIXED: Use AtomicInteger instead of regular int to avoid lambda issues
     */
    public void cleanupExpiredEntries() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(1);
        AtomicInteger removedCount = new AtomicInteger(0);  // FIXED: Use AtomicInteger
        
        rateLimitMap.entrySet().removeIf(entry -> {
            if (entry.getValue().getFirstRequestTime().isBefore(cutoffTime)) {
                removedCount.incrementAndGet();  // FIXED: Use incrementAndGet()
                return true;
            }
            return false;
        });
        
        if (removedCount.get() > 0) {  // FIXED: Use get() method
            log.info("Cleaned up {} expired rate limit entries", removedCount.get());
        }
    }
    
    /**
     * Rate limit information holder
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class RateLimitInfo {
        private int requestCount;
        private LocalDateTime firstRequestTime;
        private LocalDateTime lastRequestTime;
    }
    
    /**
     * OTP validation result
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class OtpValidationResult {
        private boolean valid;
        private String errorMessage;
        private String errorCode;
        private Integer remainingAttempts;
    }
    
    /**
     * OTP type enumeration
     */
    public enum OtpType {
        EMAIL_VERIFICATION("Email Verification"),
        LOGIN_VERIFICATION("Login Verification"), 
        PASSWORD_RESET("Password Reset"),
        PHONE_VERIFICATION("Phone Verification");
        
        private final String description;
        
        OtpType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}