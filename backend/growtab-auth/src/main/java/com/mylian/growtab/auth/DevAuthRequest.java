package com.mylian.growtab.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mylian.growtab.common.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record DevAuthRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        Role role,

        @JsonProperty("device_id")
        String deviceId,

        String timezone
) {
}