package com.istore.service;

import com.istore.config.JwtUtil;
import com.istore.model.User;
import com.istore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // ====== SIGNUP ======
    public Map<String, Object> signup(String name, String email, String phone, String password) {
        Map<String, Object> result = new HashMap<>();

        // Email already exists-ஆ?
        if (userRepository.existsByEmail(email)) {
            result.put("success", false);
            result.put("message", "Email already registered. Please sign in.");
            return result;
        }

        // Phone already exists-ஆ?
        if (userRepository.existsByPhone(phone)) {
            result.put("success", false);
            result.put("message", "Phone number already registered.");
            return result;
        }

        // New user create பண்ண
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(password)); // Password hash பண்ண
        
        userRepository.save(user);

        // JWT Token generate பண்ண
        String token = jwtUtil.generateToken(email);

        result.put("success", true);
        result.put("token", token);
        result.put("name", name);
        result.put("email", email);
        result.put("phone", phone);
        result.put("message", "Account created successfully! Welcome to iStore, " + name + "!");
        return result;
    }

    // ====== LOGIN ======
    public Map<String, Object> login(String email, String password) {
        Map<String, Object> result = new HashMap<>();

        // User find பண்ண
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "No account found with this email.");
            return result;
        }

        User user = userOpt.get();

        // Password check பண்ண
        if (!passwordEncoder.matches(password, user.getPassword())) {
            result.put("success", false);
            result.put("message", "Invalid password. Please try again.");
            return result;
        }

        // JWT Token generate பண்ண
        String token = jwtUtil.generateToken(email);

        result.put("success", true);
        result.put("token", token);
        result.put("name", user.getName());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("message", "Welcome back, " + user.getName() + "!");
        return result;
    }

    // ====== GET USER PROFILE ======
    public Map<String, Object> getProfile(String email) {
        Map<String, Object> result = new HashMap<>();

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "User not found.");
            return result;
        }

        User user = userOpt.get();
        result.put("success", true);
        result.put("name", user.getName());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("memberSince", user.getCreatedAt());
        return result;
    }

    // ====== FORGOT PASSWORD ======
    public Map<String, Object> forgotPassword(String email) {
        Map<String, Object> result = new HashMap<>();

        if (email == null || email.isBlank()) {
            result.put("success", false);
            result.put("message", "Email is required.");
            return result;
        }

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            // security: don't reveal whether account exists
            result.put("success", true);
            result.put("message", "If this email is registered, you will receive reset instructions.");
            return result;
        }

        User user = userOpt.get();
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(20));
        userRepository.save(user);

        // Dev mode: return token so frontend can reset without email setup.
        result.put("success", true);
        result.put("resetToken", token);
        result.put("message", "Password reset token generated. Use it to set a new password.");
        return result;
    }

    // ====== RESET PASSWORD ======
    public Map<String, Object> resetPassword(String token, String newPassword) {
        Map<String, Object> result = new HashMap<>();

        if (token == null || token.isBlank()) {
            result.put("success", false);
            result.put("message", "Reset token is required.");
            return result;
        }
        if (newPassword == null || newPassword.length() < 6) {
            result.put("success", false);
            result.put("message", "Password minimum 6 characters.");
            return result;
        }

        Optional<User> userOpt = userRepository.findByResetToken(token);
        if (userOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "Invalid reset token.");
            return result;
        }

        User user = userOpt.get();
        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            result.put("success", false);
            result.put("message", "Reset token expired. Please request a new one.");
            return result;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        result.put("success", true);
        result.put("message", "Password updated successfully. Please sign in.");
        return result;
    }
}
