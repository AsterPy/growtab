package com.mylian.growtab.domain.entity;

import com.mylian.growtab.common.security.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "google_id", unique = true)
    private String googleId;

    @Column(length = 100)
    private String nickname;

    @Column(name = "avatar_id", length = 100)
    private String avatarId;

    @Column(name = "solar_points", nullable = false)
    private int solarPoints;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false, length = 64)
    private String timezone;

    @Column(name = "consent_accepted_at")
    private Instant consentAcceptedAt;

    @Column(name = "active_device_id")
    private String activeDeviceId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}