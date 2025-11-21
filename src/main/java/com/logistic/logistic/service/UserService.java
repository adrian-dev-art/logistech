package com.logistic.logistic.service;

import com.logistic.logistic.model.User;
import com.logistic.logistic.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository repository;

    public List<User> findAll() {
        return repository.findAll();
    }

    public User save(User user) {
        // Logika Hashing
        if (user.getId() != null) {
            // Ini adalah Update
            User existingUser = repository.findById(user.getId()).orElse(null);
            if (existingUser != null) {
                // Cek apakah password dikosongkan di Frontend?
                // Jika kosong, berarti tidak ingin ganti password. Gunakan password lama.
                if (user.getPassword() == null || user.getPassword().isEmpty()) {
                    user.setPassword(existingUser.getPassword());
                } else {
                    // Jika ada isi, hash password baru tersebut
                    user.setPassword(hashPassword(user.getPassword()));
                }
            }
        } else {
            // Ini adalah User Baru, wajib hash password
            if (user.getPassword() != null) {
                user.setPassword(hashPassword(user.getPassword()));
            }
        }
        return repository.save(user);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }

    // Helper Function untuk Hashing SHA-256
    public String hashPassword(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Gagal melakukan hashing password", e);
        }
    }
}