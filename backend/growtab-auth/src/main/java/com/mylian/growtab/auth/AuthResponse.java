package com.mylian.growtab.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthResponse(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("is_new_user")
        boolean isNewUser,

        AuthUserDto user
) {
}