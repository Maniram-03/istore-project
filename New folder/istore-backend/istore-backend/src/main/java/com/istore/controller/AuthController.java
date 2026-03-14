package com.istore.controller;

import com.istore.config.JwtUtil;
import com.istore.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    // ====== SIGNUP - POST /api/auth/signup ======
    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String email = body.get("email");
        String phone = body.get("phone");
        String password = body.get("password");

        // Validation
        if (name == null || email == null || phone == null || password == null) {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "All fields are required."));
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "Invalid email address."));
        }

        if (!phone.matches("^[6-9][0-9]{9}$")) {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "Invalid phone number."));
        }

        if (password.length() < 6) {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "Password minimum 6 characters."));
        }

        Map<String, Object> result = authService.signup(name, email, phone, password);
        
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    // ====== LOGIN - POST /api/auth/login ======
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "Email and password required."));
        }

        Map<String, Object> result = authService.login(email, password);

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(401).body(result);
        }
    }

    // ====== GET PROFILE - GET /api/auth/profile ======
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(
            @RequestHeader("Authorization") String authHeader) {
        
        String email = getEmailFromHeader(authHeader);
        if (email == null) {
            return ResponseEntity.status(401)
                .body(Map.of("success", false, "message", "Invalid or expired token."));
        }

        Map<String, Object> result = authService.getProfile(email);
        return ResponseEntity.ok(result);
    }

    // ====== TOKEN VERIFY - GET /api/auth/verify ======
    @GetMapping("/verify")
    public ResponseEntity<Map<String, Object>> verify(
            @RequestHeader("Authorization") String authHeader) {
        
        String email = getEmailFromHeader(authHeader);
        if (email == null) {
            return ResponseEntity.status(401)
                .body(Map.of("valid", false, "message", "Token expired or invalid."));
        }

        return ResponseEntity.ok(Map.of("valid", true, "email", email));
    }

    // ====== FORGOT PASSWORD - POST /api/auth/forgot-password ======
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        Map<String, Object> result = authService.forgotPassword(email);
        if ((Boolean) result.getOrDefault("success", false)) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.badRequest().body(result);
    }

    // ====== RESET PASSWORD - POST /api/auth/reset-password ======
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        String newPassword = body.get("newPassword");
        Map<String, Object> result = authService.resetPassword(token, newPassword);
        if ((Boolean) result.getOrDefault("success", false)) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.badRequest().body(result);
    }

    // Helper: Header-ல இருந்து email எடுக்க
    private String getEmailFromHeader(String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) return null;
            return jwtUtil.getEmailFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }
}
