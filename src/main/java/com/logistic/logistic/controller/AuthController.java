package com.logistic.logistic.controller;

import com.logistic.logistic.model.User;
import com.logistic.logistic.repository.UserRepository;
import com.logistic.logistic.service.UserService; // Import Service untuk pakai hash helper
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService; // Gunakan service untuk akses fungsi hash yang sama

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        // 1. Cari user berdasarkan username
        User user = userRepository.findByUsername(username);

        // 2. Hash password yang dimasukkan user saat login
        String hashedInputPassword = userService.hashPassword(password);

        // 3. Bandingkan hash password input dengan hash password di database
        if (user != null && user.getPassword().equals(hashedInputPassword)) {
            // Login Sukses
            return ResponseEntity.ok(user);
        } else {
            // Login Gagal
            return ResponseEntity.status(401).body("Username atau password salah");
        }
    }
}