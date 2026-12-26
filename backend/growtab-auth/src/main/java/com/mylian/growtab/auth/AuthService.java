package com.mylian.growtab.auth;

import com.mylian.growtab.common.exception.ApiException;
import com.mylian.growtab.common.exception.ErrorCode;
import com.mylian.growtab.common.security.JwtService;
import com.mylian.growtab.common.security.Role;
import com.mylian.growtab.domain.entity.*;
import com.mylian.growtab.domain.repository.PlantRepository;
import com.mylian.growtab.domain.repository.UserPlantRepository;
import com.mylian.growtab.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String DEFAULT_TIMEZONE = "UTC";
    private static final int STARTER_PLANT_ID = 1;

    private final GoogleOAuthClient googleOAuthClient;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthMapper authMapper;
    private final PlantRepository plantRepository;
    private final UserPlantRepository userPlantRepository;

    @Transactional
    public AuthResponse authenticateWithGoogle(GoogleAuthRequest request) {
        GoogleUserInfo googleUser = googleOAuthClient.exchangeCodeForUserInfo(
                request.code(),
                request.codeVerifier()
        );
        Optional<User> existingUser = userRepository.findByGoogleId(googleUser.googleId());

        if (existingUser.isPresent()) {
            return handleExistingUser(existingUser.get(), request.deviceId());
        }
        return registerNewUser(googleUser, request);
    }

    private AuthResponse handleExistingUser(User user, String deviceId) {
        if (StringUtils.isNotBlank(deviceId)) {
            user.setActiveDeviceId(deviceId);
            userRepository.save(user);
        }

        String token = jwtService.generateToken(user.getId(), user.getRole());
        return new AuthResponse(token, false, authMapper.toUserDto(user));
    }

    private AuthResponse registerNewUser(GoogleUserInfo googleUser, GoogleAuthRequest request) {
        if (!Boolean.TRUE.equals(request.consent())) {
            throw new ApiException(ErrorCode.CONSENT_REQUIRED, "Consent is required for registration");
        }

        String timezone = resolveTimezone(request.timezone());
        Instant now = Instant.now();

        User newUser = User.builder()
                .email(googleUser.email())
                .googleId(googleUser.googleId())
                .nickname(googleUser.name())
                .solarPoints(0)
                .role(Role.USER)
                .timezone(timezone)
                .consentAcceptedAt(now)
                .activeDeviceId(StringUtils.trimToNull(request.deviceId()))
                .createdAt(now)
                .build();

        User savedUser = userRepository.save(newUser);
        Plant starterPlant = plantRepository.findById(STARTER_PLANT_ID)
                .orElseThrow(() -> new IllegalStateException("Starter plant not found: id=" + STARTER_PLANT_ID));

        UserPlant starterUserPlant = UserPlant.builder()
                .user(savedUser)
                .plant(starterPlant)
                .status(PlantStatus.GROWING)
                .currentStage(1)
                .growthProgress(0)
                .healthStatus(PlantHealthStatus.HAPPY)
                .lastActiveAt(now)
                .plantedAt(now)
                .build();

        userPlantRepository.save(starterUserPlant);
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