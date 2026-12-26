package com.mylian.growtab.auth;

import com.mylian.growtab.domain.entity.User;
import org.mapstruct.Mapper;

@Mapper
public interface AuthMapper {

    AuthUserDto toUserDto(User user);
}