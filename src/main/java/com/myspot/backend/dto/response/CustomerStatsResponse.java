package com.myspot.backend.dto.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerStatsResponse {
    
    private Long customerId;
    private String fullName;
    private String emailAddress;
    
    // Booking statistics
    private Integer totalBookings;
    private Integer activeBookings;
    private Integer completedBookings;
    private Integer cancelledBookings;
    
    // Payment statistics
    private Double totalAmountPaid;
    private Integer pendingPayments;
    private Double averageBookingAmount;
    
    // Rating information
    private Double averageRating;
    private Integer totalReviews;
    private Integer fiveStarReviews;
    
    // Activity information
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastActivity;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime memberSince;
    
    private Integer daysActive;
    private String membershipLevel; // BRONZE, SILVER, GOLD, PLATINUM
}