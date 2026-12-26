package com.mylian.growtab.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record GoogleAuthRequest(
        @NotBlank(message = "Google authorization code is required")
        String code,

        @JsonProperty("device_id")
        String deviceId,

        @JsonProperty("code_verifier")
        String codeVerifier,

        String timezone,

        Boolean consent
) {
}