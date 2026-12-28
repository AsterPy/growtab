package com.mylian.growtab.auth;

import com.mylian.growtab.common.exception.ApiException;
import com.mylian.growtab.common.exception.ErrorCode;
import com.mylian.growtab.common.security.JwtService;
import com.mylian.growtab.common.security.Role;
import com.mylian.growtab.domain.entity.Plant;
import com.mylian.growtab.domain.entity.PlantHealthStatus;
import com.mylian.growtab.domain.entity.PlantStatus;
import com.mylian.growtab.domain.entity.User;
import com.mylian.growtab.domain.entity.UserPlant;
import com.mylian.growtab.domain.repository.PlantRepository;
import com.mylian.growtab.domain.repository.UserPlantRepository;
import com.mylian.growtab.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

@Service
@Profile("dev")
@RequiredArgsConstructor
public class DevAuthService {

    private static final String DEFAULT_TIMEZONE = "UTC";
    private static final int STARTER_PLANT_ID = 1;

    private final UserRepository userRepository;
    private final PlantRepository plantRepository;
    private final UserPlantRepository userPlantRepository;
    private final JwtService jwtService;
    private final AuthMapper authMapper;

    @Transactional
    public AuthResponse devSignIn(DevAuthRequest request) {
        Optional<User> existingUser = userRepository.findByEmail(request.email());

        if (existingUser.isPresent()) {
            return handleExistingUser(existingUser.get(), request);
        }
        return registerDevUser(request);
    }

    private AuthResponse handleExistingUser(User user, DevAuthRequest request) {
        boolean updated = false;

        if (request.role() != null && user.getRole() != request.role()) {
            user.setRole(request.role());
            updated = true;
        }
        if (StringUtils.isNotBlank(request.deviceId())) {
            user.setActiveDeviceId(request.deviceId());
            updated = true;
        }
        if (updated) {
            userRepository.save(user);
        }

        String token = jwtService.generateToken(user.getId(), user.getRole());
        return new AuthResponse(token, false, authMapper.toUserDto(user));
    }

    private AuthResponse registerDevUser(DevAuthRequest request) {
        Role role = request.role() != null ? request.role() : Role.USER;
        String timezone = resolveTimezone(request.timezone());
        String nickname = StringUtils.substringBefore(request.email(), "@");
        Instant now = Instant.now();

        User newUser = User.builder()
                .email(request.email())
                .nickname(nickname)
                .solarPoints(0)
                .role(role)
                .timezone(timezone)
                .consentAcceptedAt(now)
                .activeDeviceId(StringUtils.trimToNull(request.deviceId()))
                .createdAt(now)
                .build();

        User savedUser = userRepository.save(newUser);

        Plant starterPlant = plantRepository.findById(STARTER_PLANT_ID)
                .orElseThrow(() -> new IllegalStateException("Starter plant not found: id=" + STARTER_PLANT_ID));

        userPlantRepository.save(UserPlant.builder()
                .user(savedUser)
                .plant(starterPlant)
                .status(PlantStatus.GROWING)
                .currentStage(1)
                .growthProgress(0)
                .healthStatus(PlantHealthStatus.HAPPY)
                .lastActiveAt(now)
                .plantedAt(now)
                .build());

        String token = jwtService.generateToken(savedUser.getId(), savedUser.getRole());
        return new AuthResponse(token, true, authMapper.toUserDto(savedUser));
    }

    private String resolveTimezone(String timezone) {
        if (StringUtils.isBlank(timezone)) {
            return DEFAULT_TIMEZONE;
        }
        try {
            return ZoneId.of(timezone).getId();
        } catch (DateTimeException ex) {
            throw new ApiException(ErrorCode.INVALID_TIMEZONE, "Invalid IANA timezone: " + timezone);
        }
    }
}