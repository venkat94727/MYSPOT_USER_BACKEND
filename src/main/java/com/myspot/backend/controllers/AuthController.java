package com.myspot.backend.controllers;

import com.myspot.backend.dto.request.CustomerRegistrationRequest;
import com.myspot.backend.dto.request.CustomerLoginRequest;
import com.myspot.backend.dto.request.OtpVerificationRequest;
import com.myspot.backend.dto.request.ResendOtpRequest;
import com.myspot.backend.dto.request.ForgotPasswordRequest;
import com.myspot.backend.dto.request.ResetPasswordRequest;
import com.myspot.backend.dto.request.RefreshTokenRequest;
import com.myspot.backend.dto.request.EmailVerificationRequest;
import com.myspot.backend.dto.response.ApiResponse;
import com.myspot.backend.dto.response.AuthenticationResponse;
import com.myspot.backend.dto.response.OtpResponse;
import com.myspot.backend.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller - COMPLETELY FIXED
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Customer authentication and account management APIs")
public class AuthController {
    
    private final AuthService authService;
    
    // ============ REGISTRATION ENDPOINTS ============
    
    @PostMapping("/register")
    @Operation(summary = "Register new customer", 
               description = "Register a new customer account with email and mobile verification")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> registerCustomer(
            @Valid @RequestBody CustomerRegistrationRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Customer registration attempt for email: {}", request.getEmailAddress());
        
        String clientIp = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        AuthenticationResponse response = authService.registerCustomer(request, clientIp, userAgent);
        
        log.info("Customer registration successful for email: {}", request.getEmailAddress());
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Registration successful! Please check your email for OTP verification."));
    }
    
    // ============ LOGIN ENDPOINTS ============
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> login(
            @Valid @RequestBody CustomerLoginRequest request,
            HttpServletRequest httpRequest) {
        AuthenticationResponse response = authService.login(request, getClientIp(httpRequest), getUserAgent(httpRequest));
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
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

    // ============ OTP VERIFICATION ENDPOINTS ============
    
    @PostMapping("/verify-otp")
    @Operation(summary = "Verify OTP", 
               description = "Verify OTP for login or email verification and complete authentication")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> verifyOtp(
            @Valid @RequestBody OtpVerificationRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("OTP verification attempt for email: {}, type: {}", 
                request.getEmailAddress(), request.getOtpType());
        
        String clientIp = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        AuthenticationResponse response = authService.verifyOtp(request, clientIp, userAgent);
        
        log.info("OTP verification successful for email: {}", request.getEmailAddress());
        
        return ResponseEntity.ok(
                ApiResponse.success(response, "OTP verified successfully! You are now logged in."));
    }
    
    @PostMapping("/resend-otp")
    @Operation(summary = "Resend OTP", 
               description = "Resend OTP code to customer email")
    public ResponseEntity<ApiResponse<OtpResponse>> resendOtp(
            @Valid @RequestBody ResendOtpRequest request) {
        
        log.info("OTP resend request for email: {}, type: {}", 
                request.getEmailAddress(), request.getOtpType());
        
        OtpResponse response = authService.resendOtp(request);
        
        log.info("OTP resent successfully for email: {}", request.getEmailAddress());
        
        return ResponseEntity.ok(
                ApiResponse.success(response, "OTP resent successfully! Please check your email."));
    }
    
    // ============ PASSWORD MANAGEMENT ENDPOINTS ============
    
    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot password", 
               description = "Send password reset link to customer email")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        
        log.info("Password reset request for email: {}", request.getEmailAddress());
        
        authService.forgotPassword(request);
        
        log.info("Password reset email sent for: {}", request.getEmailAddress());
        
        return ResponseEntity.ok(
                ApiResponse.success("Reset email sent", "Password reset instructions sent to your email address."));
    }
    
    @PostMapping("/reset-password")
    @Operation(summary = "Reset password", 
               description = "Reset password using reset token")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        
        log.info("Password reset attempt with token");
        
        authService.resetPassword(request);
        
        log.info("Password reset successful");
        
        return ResponseEntity.ok(
                ApiResponse.success("Password reset", "Your password has been reset successfully. You can now login with your new password."));
    }
    
    // ============ TOKEN MANAGEMENT ENDPOINTS ============
    
    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh JWT token", 
               description = "Generate new access token using refresh token")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        
        log.info("Token refresh request");
        
        AuthenticationResponse response = authService.refreshToken(request);
        
        log.info("Token refreshed successfully");
        
        return ResponseEntity.ok(
                ApiResponse.success(response, "Token refreshed successfully."));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Customer logout", 
               description = "Logout customer and invalidate tokens")
    public ResponseEntity<ApiResponse<String>> logout(
            @Parameter(description = "Authorization header with Bearer token")
            @RequestHeader("Authorization") String authHeader) {
        
        log.info("Logout request");
        
        authService.logout(authHeader);
        
        log.info("Logout successful");
        
        return ResponseEntity.ok(
                ApiResponse.success("Logged out", "You have been logged out successfully."));
    }
    
    // ============ ACCOUNT VERIFICATION ENDPOINTS ============
    
    @PostMapping("/verify-email")
    @Operation(summary = "Verify email address", 
               description = "Verify customer email using verification token or OTP")
    public ResponseEntity<ApiResponse<String>> verifyEmail(
            @RequestParam(required = false) String token,
            @Valid @RequestBody(required = false) OtpVerificationRequest otpRequest) {
        
        log.info("Email verification request");
        
        if (token != null) {
            authService.verifyEmailByToken(token);
            log.info("Email verified successfully using token");
            return ResponseEntity.ok(
                    ApiResponse.success("Email verified", "Your email has been verified successfully."));
        } else if (otpRequest != null) {
            authService.verifyEmailByOtp(otpRequest);
            log.info("Email verified successfully using OTP");
            return ResponseEntity.ok(
                    ApiResponse.success("Email verified", "Your email has been verified successfully."));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid request", "Either token or OTP is required for email verification."));
        }
    }
    
    @PostMapping("/send-verification-email")
    @Operation(summary = "Send verification email", 
               description = "Send verification email to customer")
    public ResponseEntity<ApiResponse<String>> sendVerificationEmail(
            @Valid @RequestBody EmailVerificationRequest request) {
        
        log.info("Verification email request for: {}", request.getEmailAddress());
        
        authService.sendVerificationEmail(request);
        
        log.info("Verification email sent for: {}", request.getEmailAddress());
        
        return ResponseEntity.ok(
                ApiResponse.success("Verification email sent", "Please check your email for verification instructions."));
    }
    
    // ============ ACCOUNT STATUS ENDPOINTS ============
    
    @GetMapping("/check-email")
    @Operation(summary = "Check email availability", 
               description = "Check if email address is available for registration")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(
            @RequestParam String email) {
        
        boolean available = authService.isEmailAvailable(email);
        String message = available ? "Email is available" : "Email is already registered";
        
        return ResponseEntity.ok(ApiResponse.success(available, message));
    }
    
    @GetMapping("/check-mobile")
    @Operation(summary = "Check mobile availability", 
               description = "Check if mobile number is available for registration")
    public ResponseEntity<ApiResponse<Boolean>> checkMobileAvailability(
            @RequestParam String mobile) {
        
        boolean available = authService.isMobileAvailable(mobile);
        String message = available ? "Mobile number is available" : "Mobile number is already registered";
        
        return ResponseEntity.ok(ApiResponse.success(available, message));
    }
    
    // ============ UTILITY METHODS ============
    
    /**
     * Extract client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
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
}