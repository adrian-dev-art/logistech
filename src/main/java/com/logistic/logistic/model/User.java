package com.logistic.logistic.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "app_user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;

    // @JsonProperty WRITE_ONLY memastikan password tidak dikirim balik ke frontend
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String fullName;

    private String role;

    // --- MANUAL GETTER & SETTER ---
    // Ditambahkan manual untuk memastikan compiler Java bisa menemukannya
    // meskipun Lombok sedang bermasalah di IntelliJ.

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}