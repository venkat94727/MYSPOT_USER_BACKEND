package com.myspot.backend.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

/**
 * Professional Email Service - FIXED VERSION
 * 
 * Handles all email communications with customers including:
 * - Welcome emails with professional formatting
 * - OTP emails with security features
 * - Login notifications
 * - Password reset emails
 * 
 * @author MySpot Development Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${app.email.from-name:MySpot Team}")
    private String fromName;
    
    @Value("${app.email.support-email:support@myspot.com}")
    private String supportEmail;
    
    @Value("${app.email.logo-url:https://myspot.com/logo.png}")
    private String logoUrl;
    
    @Value("${app.email.website-url:https://myspot.com}")
    private String websiteUrl;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a");
    
    /**
     * Send welcome email after successful registration
     */
    @Async
    public CompletableFuture<Void> sendWelcomeEmail(String toEmail, String customerName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // FIXED: Use single parameter setFrom method
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("🎉 Welcome to MySpot - Your Journey Begins!");
            
            String htmlContent = buildWelcomeEmailContent(customerName);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Welcome email sent successfully to: {}", toEmail);
            
        } catch (MessagingException e) {
            log.error("Failed to send welcome email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send welcome email", e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Send professional OTP email with security features
     */
    @Async
    public CompletableFuture<Void> sendOtpEmail(String toEmail, String customerName, 
                                               String otp, String purpose) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // FIXED: Use single parameter setFrom method
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("🔐 MySpot - Your Security Code (" + purpose + ")");
            
            String htmlContent = buildOtpEmailContent(customerName, otp, purpose);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("OTP email sent successfully to: {} for purpose: {}", toEmail, purpose);
            
        } catch (MessagingException e) {
            log.error("Failed to send OTP email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send OTP email", e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Send login notification email - FIXED VERSION
     */
    @Async
    public CompletableFuture<Void> sendLoginNotificationEmail(String toEmail, String customerName, 
                                                             LocalDateTime loginTime, String ipAddress, 
                                                             String userAgent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // FIXED: Use single parameter setFrom method instead of two parameters
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("🔔 MySpot - Login Alert for Your Account");
            
            String htmlContent = buildLoginNotificationContent(customerName, loginTime, 
                                                              ipAddress, userAgent);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Login notification email sent successfully to: {}", toEmail);
            
        } catch (MessagingException e) {
            log.error("Failed to send login notification email to: {}", toEmail, e);
            // Don't throw exception for notification emails - just log
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Send password reset email
     */
    @Async
    public CompletableFuture<Void> sendPasswordResetEmail(String toEmail, String customerName, 
                                                          String resetToken) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // FIXED: Use single parameter setFrom method
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("🔑 MySpot - Reset Your Password");
            
            String htmlContent = buildPasswordResetContent(customerName, resetToken);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Password reset email sent successfully to: {}", toEmail);
            
        } catch (MessagingException e) {
            log.error("Failed to send password reset email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send password reset email", e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Build professional welcome email content
     */
    private String buildWelcomeEmailContent(String customerName) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Welcome to MySpot</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f5f5;">
                <table cellpadding="0" cellspacing="0" width="100%%" style="background-color: #f5f5f5; padding: 20px;">
                    <tr>
                        <td align="center">
                            <table cellpadding="0" cellspacing="0" width="600" style="background-color: #ffffff; border-radius: 10px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);">
                                <!-- Header -->
                                <tr>
                                    <td style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 40px 30px; text-align: center; border-radius: 10px 10px 0 0;">
                                        <h1 style="color: #ffffff; margin: 0; font-size: 28px; font-weight: 600;">
                                            🏠 Welcome to MySpot!
                                        </h1>
                                        <p style="color: #f0f0f0; margin: 10px 0 0; font-size: 16px;">
                                            Your trusted PG & Hostel booking platform
                                        </p>
                                    </td>
                                </tr>
                                
                                <!-- Content -->
                                <tr>
                                    <td style="padding: 40px 30px;">
                                        <h2 style="color: #333333; margin: 0 0 20px; font-size: 24px;">
                                            Hello %s! 👋
                                        </h2>
                                        
                                        <p style="color: #666666; margin: 0 0 20px; font-size: 16px; line-height: 1.6;">
                                            Thank you for joining MySpot! We're excited to help you find the perfect accommodation for your needs.
                                        </p>
                                        
                                        <div style="background-color: #f8f9fa; border-radius: 8px; padding: 25px; margin: 30px 0;">
                                            <h3 style="color: #495057; margin: 0 0 15px; font-size: 18px;">
                                                🎯 What you can do now:
                                            </h3>
                                            <ul style="color: #666666; margin: 0; padding-left: 20px; line-height: 1.8;">
                                                <li>Search for PG accommodations in your preferred location</li>
                                                <li>View detailed property information with high-quality photos</li>
                                                <li>Connect directly with property owners</li>
                                                <li>Book your ideal accommodation with secure payments</li>
                                                <li>Manage your bookings and track payment history</li>
                                            </ul>
                                        </div>
                                        
                                        <div style="text-align: center; margin: 30px 0;">
                                            <a href="%s" style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: #ffffff; text-decoration: none; padding: 12px 30px; border-radius: 25px; font-weight: 600; display: inline-block;">
                                                Start Exploring 🚀
                                            </a>
                                        </div>
                                        
                                        <p style="color: #999999; margin: 30px 0 0; font-size: 14px; line-height: 1.5; border-top: 1px solid #eeeeee; padding-top: 20px;">
                                            Need help? Our support team is here for you 24/7. 
                                            <br>Contact us at <a href="mailto:%s" style="color: #667eea;">%s</a>
                                        </p>
                                    </td>
                                </tr>
                                
                                <!-- Footer -->
                                <tr>
                                    <td style="background-color: #f8f9fa; padding: 20px 30px; text-align: center; border-radius: 0 0 10px 10px;">
                                        <p style="color: #999999; margin: 0; font-size: 12px;">
                                            © 2025 MySpot. All rights reserved.
                                            <br>
                                            This email was sent to you because you created an account on MySpot.
                                        </p>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """, customerName, websiteUrl, supportEmail, supportEmail);
    }
    
    /**
     * Build professional OTP email content with security features
     */
    private String buildOtpEmailContent(String customerName, String otp, String purpose) {
        String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>MySpot - Security Verification</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f5f5;">
                <table cellpadding="0" cellspacing="0" width="100%%" style="background-color: #f5f5f5; padding: 20px;">
                    <tr>
                        <td align="center">
                            <table cellpadding="0" cellspacing="0" width="600" style="background-color: #ffffff; border-radius: 10px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);">
                                
                                <!-- Header -->
                                <tr>
                                    <td style="background: linear-gradient(135deg, #4facfe 0%%, #00f2fe 100%%); padding: 30px; text-align: center; border-radius: 10px 10px 0 0;">
                                        <div style="background-color: rgba(255,255,255,0.2); border-radius: 50px; width: 80px; height: 80px; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center;">
                                            <span style="font-size: 40px;">🔐</span>
                                        </div>
                                        <h1 style="color: #ffffff; margin: 0; font-size: 24px; font-weight: 600;">
                                            Security Verification
                                        </h1>
                                        <p style="color: #f0f0f0; margin: 10px 0 0; font-size: 14px;">
                                            MySpot - Secure Access Code
                                        </p>
                                    </td>
                                </tr>
                                
                                <!-- Content -->
                                <tr>
                                    <td style="padding: 40px 30px;">
                                        <h2 style="color: #333333; margin: 0 0 20px; font-size: 20px;">
                                            Hello %s,
                                        </h2>
                                        
                                        <p style="color: #666666; margin: 0 0 25px; font-size: 16px; line-height: 1.6;">
                                            We received a request for <strong>%s</strong> on your MySpot account.
                                        </p>
                                        
                                        <div style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); border-radius: 12px; padding: 30px; text-align: center; margin: 30px 0;">
                                            <p style="color: #ffffff; margin: 0 0 10px; font-size: 16px; font-weight: 500;">
                                                Your verification code is:
                                            </p>
                                            <div style="background-color: rgba(255,255,255,0.2); border-radius: 8px; padding: 20px; margin: 15px 0;">
                                                <span style="color: #ffffff; font-size: 32px; font-weight: 700; letter-spacing: 8px; font-family: 'Courier New', monospace;">
                                                    %s
                                                </span>
                                            </div>
                                            <p style="color: #f0f0f0; margin: 10px 0 0; font-size: 14px;">
                                                Valid for 5 minutes only
                                            </p>
                                        </div>
                                        
                                        <!-- Security Information -->
                                        <div style="background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 20px; margin: 25px 0; border-radius: 0 5px 5px 0;">
                                            <h4 style="color: #856404; margin: 0 0 10px; font-size: 16px;">
                                                🛡️ Security Guidelines:
                                            </h4>
                                            <ul style="color: #856404; margin: 0; padding-left: 20px; font-size: 14px; line-height: 1.6;">
                                                <li>Never share this code with anyone</li>
                                                <li>MySpot will never ask for your OTP over phone or email</li>
                                                <li>This code expires in 5 minutes</li>
                                                <li>If you didn't request this, contact support immediately</li>
                                            </ul>
                                        </div>
                                        
                                        <div style="text-align: center; margin: 30px 0;">
                                            <p style="color: #999999; font-size: 14px; margin: 0;">
                                                Request made on %s
                                            </p>
                                        </div>
                                        
                                        <div style="background-color: #f8f9fa; border-radius: 8px; padding: 20px; margin: 25px 0;">
                                            <p style="color: #666666; margin: 0 0 10px; font-size: 14px; font-weight: 600;">
                                                Didn't request this code?
                                            </p>
                                            <p style="color: #666666; margin: 0; font-size: 14px; line-height: 1.5;">
                                                If you didn't request this verification code, please ignore this email or 
                                                <a href="mailto:%s" style="color: #667eea; text-decoration: none;">contact our security team</a> 
                                                immediately if you're concerned about unauthorized access.
                                            </p>
                                        </div>
                                    </td>
                                </tr>
                                
                                <!-- Footer -->
                                <tr>
                                    <td style="background-color: #f8f9fa; padding: 20px 30px; text-align: center; border-radius: 0 0 10px 10px;">
                                        <p style="color: #999999; margin: 0; font-size: 12px;">
                                            © 2025 MySpot. All rights reserved. | Security & Privacy Protected
                                            <br>
                                            This is an automated security message. Please do not reply to this email.
                                        </p>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """, customerName, purpose, otp, currentTime, supportEmail);
    }
    
    /**
     * Build login notification content
     */
    private String buildLoginNotificationContent(String customerName, LocalDateTime loginTime, 
                                                String ipAddress, String userAgent) {
        String formattedTime = loginTime.format(DATE_TIME_FORMATTER);
        
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>MySpot - Login Alert</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f5f5;">
                <table cellpadding="0" cellspacing="0" width="100%%" style="background-color: #f5f5f5; padding: 20px;">
                    <tr>
                        <td align="center">
                            <table cellpadding="0" cellspacing="0" width="600" style="background-color: #ffffff; border-radius: 10px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);">
                                
                                <!-- Header -->
                                <tr>
                                    <td style="background: linear-gradient(135deg, #11998e 0%%, #38ef7d 100%%); padding: 30px; text-align: center; border-radius: 10px 10px 0 0;">
                                        <div style="background-color: rgba(255,255,255,0.2); border-radius: 50px; width: 60px; height: 60px; margin: 0 auto 15px; display: flex; align-items: center; justify-content: center;">
                                            <span style="font-size: 30px;">🔔</span>
                                        </div>
                                        <h1 style="color: #ffffff; margin: 0; font-size: 22px; font-weight: 600;">
                                            Login Alert
                                        </h1>
                                    </td>
                                </tr>
                                
                                <!-- Content -->
                                <tr>
                                    <td style="padding: 30px;">
                                        <p style="color: #333333; margin: 0 0 20px; font-size: 16px;">
                                            Hello %s,
                                        </p>
                                        
                                        <p style="color: #666666; margin: 0 0 20px; font-size: 15px; line-height: 1.6;">
                                            We noticed a successful login to your MySpot account. Here are the details:
                                        </p>
                                        
                                        <div style="background-color: #f8f9fa; border-radius: 8px; padding: 20px; margin: 20px 0;">
                                            <table cellpadding="0" cellspacing="0" width="100%%">
                                                <tr>
                                                    <td style="color: #666666; font-size: 14px; padding: 8px 0; font-weight: 600; width: 30%%;">
                                                        📅 Time:
                                                    </td>
                                                    <td style="color: #333333; font-size: 14px; padding: 8px 0;">
                                                        %s
                                                    </td>
                                                </tr>
                                                <tr>
                                                    <td style="color: #666666; font-size: 14px; padding: 8px 0; font-weight: 600;">
                                                        🌍 IP Address:
                                                    </td>
                                                    <td style="color: #333333; font-size: 14px; padding: 8px 0;">
                                                        %s
                                                    </td>
                                                </tr>
                                                <tr>
                                                    <td style="color: #666666; font-size: 14px; padding: 8px 0; font-weight: 600;">
                                                        💻 Device:
                                                    </td>
                                                    <td style="color: #333333; font-size: 14px; padding: 8px 0;">
                                                        %s
                                                    </td>
                                                </tr>
                                            </table>
                                        </div>
                                        
                                        <div style="background-color: #d4edda; border-left: 4px solid #28a745; padding: 15px; margin: 20px 0; border-radius: 0 5px 5px 0;">
                                            <p style="color: #155724; margin: 0; font-size: 14px; font-weight: 600;">
                                                ✅ If this was you, no action is needed.
                                            </p>
                                        </div>
                                        
                                        <div style="background-color: #f8d7da; border-left: 4px solid #dc3545; padding: 15px; margin: 20px 0; border-radius: 0 5px 5px 0;">
                                            <p style="color: #721c24; margin: 0 0 10px; font-size: 14px; font-weight: 600;">
                                                ⚠️ If this wasn't you, please:
                                            </p>
                                            <ul style="color: #721c24; margin: 0; padding-left: 20px; font-size: 13px; line-height: 1.5;">
                                                <li>Change your password immediately</li>
                                                <li>Enable two-factor authentication</li>
                                                <li>Contact our support team</li>
                                            </ul>
                                        </div>
                                        
                                        <div style="text-align: center; margin: 25px 0;">
                                            <a href="mailto:%s" style="background-color: #dc3545; color: #ffffff; text-decoration: none; padding: 10px 25px; border-radius: 5px; font-size: 14px; display: inline-block;">
                                                Report Suspicious Activity
                                            </a>
                                        </div>
                                    </td>
                                </tr>
                                
                                <!-- Footer -->
                                <tr>
                                    <td style="background-color: #f8f9fa; padding: 20px 30px; text-align: center; border-radius: 0 0 10px 10px;">
                                        <p style="color: #999999; margin: 0; font-size: 12px;">
                                            © 2025 MySpot. This is an automated security alert.
                                        </p>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """, customerName, formattedTime, ipAddress, userAgent, supportEmail);
    }
    
    /**
     * Build password reset email content
     */
    private String buildPasswordResetContent(String customerName, String resetToken) {
        String resetUrl = websiteUrl + "/reset-password?token=" + resetToken;
        
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>MySpot - Reset Password</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f5f5;">
                <table cellpadding="0" cellspacing="0" width="100%%" style="background-color: #f5f5f5; padding: 20px;">
                    <tr>
                        <td align="center">
                            <table cellpadding="0" cellspacing="0" width="600" style="background-color: #ffffff; border-radius: 10px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);">
                                
                                <!-- Header -->
                                <tr>
                                    <td style="background: linear-gradient(135deg, #f093fb 0%%, #f5576c 100%%); padding: 30px; text-align: center; border-radius: 10px 10px 0 0;">
                                        <div style="background-color: rgba(255,255,255,0.2); border-radius: 50px; width: 70px; height: 70px; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center;">
                                            <span style="font-size: 35px;">🔑</span>
                                        </div>
                                        <h1 style="color: #ffffff; margin: 0; font-size: 24px; font-weight: 600;">
                                            Reset Your Password
                                        </h1>
                                    </td>
                                </tr>
                                
                                <!-- Content -->
                                <tr>
                                    <td style="padding: 30px;">
                                        <h2 style="color: #333333; margin: 0 0 20px; font-size: 20px;">
                                            Hello %s,
                                        </h2>
                                        
                                        <p style="color: #666666; margin: 0 0 25px; font-size: 16px; line-height: 1.6;">
                                            We received a request to reset your MySpot account password. Click the button below to create a new password:
                                        </p>
                                        
                                        <div style="text-align: center; margin: 30px 0;">
                                            <a href="%s" style="background: linear-gradient(135deg, #f093fb 0%%, #f5576c 100%%); color: #ffffff; text-decoration: none; padding: 15px 30px; border-radius: 25px; font-weight: 600; display: inline-block; font-size: 16px;">
                                                Reset Password 🔐
                                            </a>
                                        </div>
                                        
                                        <div style="background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 15px; margin: 25px 0; border-radius: 0 5px 5px 0;">
                                            <p style="color: #856404; margin: 0; font-size: 14px;">
                                                <strong>⏰ This link expires in 24 hours</strong> for your security.
                                            </p>
                                        </div>
                                        
                                        <p style="color: #666666; margin: 20px 0; font-size: 14px; line-height: 1.6;">
                                            If the button doesn't work, copy and paste this link into your browser:
                                            <br>
                                            <span style="word-break: break-all; color: #667eea;">%s</span>
                                        </p>
                                        
                                        <div style="background-color: #f8f9fa; border-radius: 8px; padding: 20px; margin: 25px 0;">
                                            <p style="color: #666666; margin: 0; font-size: 14px; line-height: 1.5;">
                                                <strong>Didn't request a password reset?</strong>
                                                <br>
                                                You can safely ignore this email. Your password will not be changed.
                                            </p>
                                        </div>
                                    </td>
                                </tr>
                                
                                <!-- Footer -->
                                <tr>
                                    <td style="background-color: #f8f9fa; padding: 20px 30px; text-align: center; border-radius: 0 0 10px 10px;">
                                        <p style="color: #999999; margin: 0; font-size: 12px;">
                                            © 2025 MySpot. All rights reserved.
                                            <br>
                                            For security reasons, this is an automated message. Please do not reply.
                                        </p>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """, customerName, resetUrl, resetUrl);
    }
}