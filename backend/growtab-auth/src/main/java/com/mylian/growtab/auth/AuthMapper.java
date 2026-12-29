package com.mylian.growtab.auth;

import com.mylian.growtab.domain.entity.User;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(imports = StringUtils.class)
public interface AuthMapper {

    AuthUserDto toUserDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "avatarId", ignore = true)
    @Mapping(target = "email", source = "googleUser.email")
    @Mapping(target = "googleId", source = "googleUser.googleId")
    @Mapping(target = "nickname", source = "googleUser.name")
    @Mapping(target = "solarPoints", constant = "0")
    @Mapping(target = "role", constant = "USER")
    @Mapping(target = "timezone", source = "timezone")
    @Mapping(target = "consentAcceptedAt", source = "now")
    @Mapping(target = "createdAt", source = "now")
    @Mapping(target = "activeDeviceId", expression = "java(StringUtils.trimToNull(deviceId))")
    User toEntity(GoogleUserInfo googleUser, String timezone, String deviceId, Instant now);
}