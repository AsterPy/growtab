package com.mylian.growtab.auth;

public record GoogleUserInfo(
        String googleId,
        String email,
        String name
) {
}