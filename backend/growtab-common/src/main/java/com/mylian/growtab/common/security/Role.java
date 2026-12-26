package com.mylian.growtab.common.security;

public enum Role {
    USER,
    ADMIN;

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
