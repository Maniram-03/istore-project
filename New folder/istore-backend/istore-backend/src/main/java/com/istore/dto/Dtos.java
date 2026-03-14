package com.istore.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// ========== AUTH DTOs ==========

// Signup request
@Data
class SignupRequest {
    @NotBlank(message = "Name required")
    public String name;

    @Email(message = "Valid email required")
    @NotBlank(message = "Email required")
    public String email;

    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Valid 10-digit phone required")
    public String phone;

    @NotBlank(message = "Password required")
    @Size(min = 6, message = "Password min 6 characters")
    public String password;
}

// Login request
@Data
class LoginRequest {
    @Email
    @NotBlank
    public String email;

    @NotBlank
    public String password;
}

// Auth response (after login/signup)
@Data
class AuthResponse {
    public String token;
    public String name;
    public String email;
    public String phone;
    public String message;

    public AuthResponse(String token, String name, String email, String phone, String message) {
        this.token = token;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.message = message;
    }
}

// ========== ORDER DTOs ==========

// Place order request
@Data
class PlaceOrderRequest {
    @NotBlank
    public String customerName;

    @Email
    @NotBlank
    public String customerEmail;

    @Pattern(regexp = "^[6-9][0-9]{9}$")
    public String customerPhone;

    @NotBlank
    public String model;

    @NotBlank
    public String paymentMethod; // cod, card, upi

    @NotBlank
    public String shippingAddress;
}

// Order response
@Data
class OrderResponse {
    public String orderId;
    public String model;
    public Long amount;
    public String status;
    public String orderDate;
    public String estimatedDelivery;
    public String paymentMethod;
    public String message;
}

// API Error response
@Data
class ErrorResponse {
    public String error;
    public String message;

    public ErrorResponse(String error, String message) {
        this.error = error;
        this.message = message;
    }
}
