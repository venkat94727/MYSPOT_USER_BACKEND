package com.myspot.backend.services;

import com.myspot.backend.dto.request.*;
import com.myspot.backend.dto.response.*;
import com.myspot.backend.entities.Customer;
import com.myspot.backend.repositories.CustomerRepository;
import com.myspot.backend.security.JwtTokenProvider;

import jakarta.servlet.http.HttpServletRequest;

import com.myspot.backend.exceptions.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Authentication Service - FIXED VERSION
 * 
 * Handles all authentication-related business logic including:
 * - Customer registration with email verification
 * - Login with OTP verification
 * - Password reset functionality
 * - JWT token management
 * 
 * @author MySpot Development Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
    
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final EmailService emailService;
    private final OtpService otpService;
    private final ModelMapper modelMapper;
    
    // ============ REGISTRATION METHODS ============
    
    /**
     * Register new customer with email verification
     */
    public AuthenticationResponse registerCustomer(CustomerRegistrationRequest request, 
                                                  String clientIp, String userAgent) {
        log.info("Starting customer registration for email: {}", request.getEmailAddress());
        
        // Validate unique constraints
        validateEmailUniqueness(request.getEmailAddress());
        validateMobileUniqueness(request.getMobileNumber());
        
        // Create customer entity
        Customer customer = createCustomerFromRequest(request);
        
        // Save customer
        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer saved with ID: {}", savedCustomer.getCustomerId());
        
        // Generate and send email verification OTP
        String otp = otpService.generateOtp();
        LocalDateTime expiryTime = otpService.getOtpExpiryTime();
        
        // Update customer with OTP
        customerRepository.setEmailOtp(savedCustomer.getEmailAddress(), otp, expiryTime);
        
        // Send welcome email and OTP
        emailService.sendWelcomeEmail(savedCustomer.getEmailAddress(), savedCustomer.getFullName());
        emailService.sendOtpEmail(savedCustomer.getEmailAddress(), savedCustomer.getFullName(), 
                                 otp, OtpService.OtpType.EMAIL_VERIFICATION.getDescription());
        
        // Generate tokens (user needs to verify email before full access)
        String accessToken = jwtTokenProvider.generateAccessToken(
                savedCustomer.getEmailAddress(), savedCustomer.getCustomerId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(
                savedCustomer.getEmailAddress(), savedCustomer.getCustomerId());
        
        CustomerProfileResponse customerProfile = modelMapper.map(savedCustomer, CustomerProfileResponse.class);
        
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpirationInMs() / 1000)
                .refreshExpiresIn(86400L) // 24 hours
                .customer(customerProfile)
                .loginTime(LocalDateTime.now())
                .message("Registration successful! Please verify your email with the OTP sent.")
                .emailVerified(false)
                .phoneVerified(false)
                .profileComplete(calculateProfileCompletion(savedCustomer))
                .sessionId(UUID.randomUUID().toString())
                .deviceInfo(userAgent)
                .location(clientIp)
                .build();
    }
    
    // ============ LOGIN METHODS ============
    
    /**
     * Authenticate customer and send login OTP
     */
    public AuthenticationResponse login(CustomerLoginRequest request, String clientIp, String userAgent) {
        Customer customer = customerRepository.findByEmailAddress(request.getEmailAddress())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), customer.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(customer.getEmailAddress(), customer.getCustomerId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(customer.getEmailAddress(), customer.getCustomerId());

        CustomerProfileResponse customerProfile = modelMapper.map(customer, CustomerProfileResponse.class);

        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpirationInMs())
                .customer(customerProfile)
                .build();
    }


    
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }

    private String getUserAgent(HttpServletRequest request) {
        return request.getHeader("User-Agent");
    }

    // ============ OTP VERIFICATION METHODS ============
    
    /**
     * Verify OTP and complete authentication
     */
    public AuthenticationResponse verifyOtp(OtpVerificationRequest request, 
                                           String clientIp, String userAgent) {
        log.info("Starting OTP verification for email: {} type: {}", 
                request.getEmailAddress(), request.getOtpType());
        
        Customer customer = customerRepository.findByEmailAddress(request.getEmailAddress())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        
        // Validate OTP
        OtpService.OtpValidationResult validationResult = otpService.validateOtp(
                request.getOtp(), customer.getEmailOtp(), 
                customer.getOtpExpiryTime(), customer.getOtpAttempts());
        
        if (!validationResult.isValid()) {
            // Increment attempts for invalid OTP
            customerRepository.incrementOtpAttempts(customer.getEmailAddress());
            throw new BusinessException(validationResult.getErrorMessage(), 
                    validationResult.getErrorCode());
        }
        
        // Handle different OTP types
        if ("EMAIL_VERIFICATION".equals(request.getOtpType())) {
            customerRepository.markEmailAsVerified(customer.getEmailAddress());
        }
        
        // Clear OTP data after successful verification
        customerRepository.clearOtpData(customer.getEmailAddress());
        
        // Update last login
        customerRepository.updateLastLogin(customer.getCustomerId(), LocalDateTime.now());
        
        // Send login notification
        emailService.sendLoginNotificationEmail(customer.getEmailAddress(), customer.getFullName(),
                LocalDateTime.now(), clientIp, userAgent);
        
        // Generate fresh tokens
        String accessToken = jwtTokenProvider.generateAccessToken(
                customer.getEmailAddress(), customer.getCustomerId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(
                customer.getEmailAddress(), customer.getCustomerId());
        
        // Refresh customer data
        Customer updatedCustomer = customerRepository.findById(customer.getCustomerId())
                .orElse(customer);
        
        CustomerProfileResponse customerProfile = modelMapper.map(updatedCustomer, CustomerProfileResponse.class);
        
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpirationInMs() / 1000)
                .refreshExpiresIn(86400L)
                .customer(customerProfile)
                .loginTime(LocalDateTime.now())
                .message("Login successful! Welcome back.")
                .emailVerified(updatedCustomer.getEmailVerified())
                .phoneVerified(updatedCustomer.getPhoneVerified())
                .profileComplete(calculateProfileCompletion(updatedCustomer))
                .sessionId(UUID.randomUUID().toString())
                .deviceInfo(userAgent)
                .location(clientIp)
                .build();
    }
    
    /**
     * Resend OTP
     */
    public OtpResponse resendOtp(ResendOtpRequest request) {
        log.info("Resending OTP for email: {} type: {}", 
                request.getEmailAddress(), request.getOtpType());
        
        Customer customer = customerRepository.findByEmailAddress(request.getEmailAddress())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        
        // Check rate limiting
        if (!otpService.canRequestOtp(customer.getEmailAddress())) {
            throw new BusinessException("Too many OTP requests. Please try again later.",
                    "OTP_RATE_LIMITED");
        }
        
        // Generate new OTP
        String otp = otpService.generateOtp();
        LocalDateTime expiryTime = otpService.getOtpExpiryTime();
        
        customerRepository.setEmailOtp(customer.getEmailAddress(), otp, expiryTime);
        
        // Determine OTP type and send appropriate email
        OtpService.OtpType otpType = OtpService.OtpType.valueOf(request.getOtpType());
        emailService.sendOtpEmail(customer.getEmailAddress(), customer.getFullName(), 
                                 otp, otpType.getDescription());
        
        return OtpResponse.builder()
                .message("OTP resent successfully")
                .otpType(request.getOtpType())
                .sentTo(maskEmail(customer.getEmailAddress()))
                .expiryMinutes(5)
                .remainingAttempts(3)
                .remainingRequests(otpService.getRemainingRequests(customer.getEmailAddress()))
                .sentAt(LocalDateTime.now())
                .expiresAt(expiryTime)
                .canResend(true)
                .resendAvailableIn(60)
                .build();
    }
    
    // ============ PASSWORD MANAGEMENT METHODS ============
    
    /**
     * Initiate password reset process
     */
    public void forgotPassword(ForgotPasswordRequest request) {
        log.info("Password reset requested for email: {}", request.getEmailAddress());
        
        Customer customer = customerRepository.findByEmailAddress(request.getEmailAddress())
                .orElseThrow(() -> new ResourceNotFoundException("Email address not found"));
        
        // Generate reset token
        String resetToken = UUID.randomUUID().toString();
        LocalDateTime expiry = LocalDateTime.now().plusHours(24);
        
        customerRepository.setPasswordResetToken(customer.getEmailAddress(), resetToken, expiry);
        
        // Send reset email
        emailService.sendPasswordResetEmail(customer.getEmailAddress(), customer.getFullName(), resetToken);
        
        log.info("Password reset email sent to: {}", request.getEmailAddress());
    }
    
    /**
     * Reset password using token
     */
    public void resetPassword(ResetPasswordRequest request) {
        log.info("Password reset attempt with token");
        
        Customer customer = customerRepository.findByValidPasswordResetToken(request.getResetToken())
                .orElseThrow(() -> new BusinessException("Invalid or expired reset token", "INVALID_RESET_TOKEN"));
        
        // Update password
        String encodedPassword = passwordEncoder.encode(request.getNewPassword());
        customerRepository.updatePassword(customer.getCustomerId(), encodedPassword);
        
        // Clear reset token
        customerRepository.clearPasswordResetToken(customer.getCustomerId());
        
        // Reset login attempts
        customerRepository.resetLoginAttempts(customer.getEmailAddress());
        
        log.info("Password reset successful for customer ID: {}", customer.getCustomerId());
    }
    
    // ============ TOKEN MANAGEMENT METHODS ============
    
    /**
     * Refresh JWT token
     */
    public AuthenticationResponse refreshToken(RefreshTokenRequest request) {
        log.info("Token refresh attempt");
        
        if (!jwtTokenProvider.validateToken(request.getRefreshToken())) {
            throw new BusinessException("Invalid refresh token", "INVALID_REFRESH_TOKEN");
        }
        
        String email = jwtTokenProvider.getUsernameFromToken(request.getRefreshToken());
        Long customerId = jwtTokenProvider.getCustomerIdFromToken(request.getRefreshToken());
        
        Customer customer = customerRepository.findByEmailAddressAndIsActiveTrue(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found or inactive"));
        
        // Generate new tokens
        String newAccessToken = jwtTokenProvider.generateAccessToken(email, customerId);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(email, customerId);
        
        CustomerProfileResponse customerProfile = modelMapper.map(customer, CustomerProfileResponse.class);
        
        return AuthenticationResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpirationInMs() / 1000)
                .refreshExpiresIn(86400L)
                .customer(customerProfile)
                .loginTime(LocalDateTime.now())
                .message("Token refreshed successfully")
                .build();
    }
    
    /**
     * Logout customer
     */
    public void logout(String authHeader) {
        // In a production system, you would add the token to a blacklist
        // For now, we'll just log the logout
        log.info("Customer logout processed");
    }
    
    // ============ EMAIL VERIFICATION METHODS ============
    
    /**
     * Verify email by token
     */
    public void verifyEmailByToken(String token) {
        // Implementation would depend on how you generate email verification tokens
        log.info("Email verification by token: {}", token);
    }
    
    /**
     * Verify email by OTP
     */
    public void verifyEmailByOtp(OtpVerificationRequest request) {
        Customer customer = customerRepository.findByEmailAddress(request.getEmailAddress())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        
        OtpService.OtpValidationResult validationResult = otpService.validateOtp(
                request.getOtp(), customer.getEmailOtp(), 
                customer.getOtpExpiryTime(), customer.getOtpAttempts());
        
        if (!validationResult.isValid()) {
            customerRepository.incrementOtpAttempts(customer.getEmailAddress());
            throw new BusinessException(validationResult.getErrorMessage(), 
                    validationResult.getErrorCode());
        }
        
        customerRepository.markEmailAsVerified(customer.getEmailAddress());
        customerRepository.clearOtpData(customer.getEmailAddress());
        
        log.info("Email verified successfully for: {}", request.getEmailAddress());
    }
    
    /**
     * Send verification email
     */
    public void sendVerificationEmail(EmailVerificationRequest request) {
        Customer customer = customerRepository.findByEmailAddress(request.getEmailAddress())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        
        if (customer.getEmailVerified()) {
            throw new BusinessException("Email is already verified", "EMAIL_ALREADY_VERIFIED");
        }
        
        // Generate and send OTP
        String otp = otpService.generateOtp();
        LocalDateTime expiryTime = otpService.getOtpExpiryTime();
        
        customerRepository.setEmailOtp(customer.getEmailAddress(), otp, expiryTime);
        emailService.sendOtpEmail(customer.getEmailAddress(), customer.getFullName(), 
                                 otp, OtpService.OtpType.EMAIL_VERIFICATION.getDescription());
        
        log.info("Verification email sent to: {}", request.getEmailAddress());
    }
    
    // ============ AVAILABILITY CHECK METHODS ============
    
    /**
     * Check if email is available
     */
    public boolean isEmailAvailable(String email) {
        return !customerRepository.existsByEmailAddress(email);
    }
    
    /**
     * Check if mobile is available
     */
    public boolean isMobileAvailable(String mobile) {
        return !customerRepository.existsByMobileNumber(mobile);
    }
    
    // ============ PRIVATE HELPER METHODS ============
    
    private void validateEmailUniqueness(String email) {
        if (customerRepository.existsByEmailAddress(email)) {
            throw new DuplicateResourceException("Email address is already registered");
        }
    }
    
    private void validateMobileUniqueness(String mobile) {
        if (customerRepository.existsByMobileNumber(mobile)) {
            throw new DuplicateResourceException("Mobile number is already registered");
        }
    }
    
    private Customer createCustomerFromRequest(CustomerRegistrationRequest request) {
        return Customer.builder()
                .fullName(request.getFullName())
                .emailAddress(request.getEmailAddress().toLowerCase())
                .mobileNumber(request.getMobileNumber())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .preferredLanguage(request.getPreferredLanguage())
                .marketingConsent(request.getMarketingConsent())
                .emergencyContactName(request.getEmergencyContactName())
                .emergencyContactNumber(request.getEmergencyContactNumber())
                .isActive(true)
                .emailVerified(false)
                .phoneVerified(false)
                .build();
    }
    
    private void validateAccountStatus(Customer customer) {
        if (!customer.getIsActive()) {
            throw new BusinessException("Account is deactivated. Please contact support.", 
                    "ACCOUNT_DEACTIVATED");
        }
        
        if (customer.isAccountLocked()) {
            throw new BusinessException("Account is temporarily locked due to multiple failed login attempts. Please try again later.", 
                    "ACCOUNT_LOCKED");
        }
    }
    
    private void handleFailedLogin(Customer customer) {
        customerRepository.incrementLoginAttempts(customer.getEmailAddress(), 
                LocalDateTime.now().plusMinutes(30));
        log.warn("Failed login attempt for email: {}, attempts: {}", 
                customer.getEmailAddress(), customer.getLoginAttempts() + 1);
    }
    
    private boolean calculateProfileCompletion(Customer customer) {
        int completedFields = 0;
        int totalFields = 8;
        
        if (customer.getFullName() != null && !customer.getFullName().trim().isEmpty()) completedFields++;
        if (customer.getEmailAddress() != null && !customer.getEmailAddress().trim().isEmpty()) completedFields++;
        if (customer.getMobileNumber() != null && !customer.getMobileNumber().trim().isEmpty()) completedFields++;
        if (customer.getDateOfBirth() != null) completedFields++;
        if (customer.getGender() != null) completedFields++;
        if (customer.getCity() != null && !customer.getCity().trim().isEmpty()) completedFields++;
        if (customer.getEmergencyContactName() != null && !customer.getEmergencyContactName().trim().isEmpty()) completedFields++;
        if (customer.getIdProofType() != null && !customer.getIdProofType().trim().isEmpty()) completedFields++;
        
        return completedFields >= 6; // Consider profile complete if 75% fields are filled
    }
    
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        
        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];
        
        if (username.length() <= 2) {
            return "*".repeat(username.length()) + "@" + domain;
        }
        
        return username.substring(0, 2) + "*".repeat(username.length() - 2) + "@" + domain;
    }
}