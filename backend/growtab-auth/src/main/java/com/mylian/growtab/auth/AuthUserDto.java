package com.mylian.growtab.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mylian.growtab.common.security.Role;

import java.time.Instant;
import java.util.UUID;

public record AuthUserDto(
        UUID id,
        String email,
        String nickname,
        @JsonProperty("avatar_id")
        String avatarId,
        Role role,
        String timezone,
        @JsonProperty("created_at")
        Instant createdAt
) {
}