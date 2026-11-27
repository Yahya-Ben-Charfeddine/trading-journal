package com.danzo.backend.user;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;



@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email",nullable = false,unique = true)
    private String email;


    @Column(name = "password_hash",nullable = false)
    private String passwordHash;


    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "timezone", nullable = false)
    private String timezone = "Europe/Berlin";

    @CreationTimestamp
    @Column(name = "created_at",nullable = false ,updatable = false)
    private Instant createdAt;


    public User(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }
}

