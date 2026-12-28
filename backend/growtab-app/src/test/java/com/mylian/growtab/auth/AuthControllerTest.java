package com.mylian.growtab.auth;

import com.clickhouse.client.api.Client;
import com.mylian.growtab.common.exception.ApiException;
import com.mylian.growtab.common.exception.ErrorCode;
import com.mylian.growtab.domain.entity.Plant;
import com.mylian.growtab.domain.entity.PlantHealthStatus;
import com.mylian.growtab.domain.entity.User;
import com.mylian.growtab.domain.entity.UserPlant;
import com.mylian.growtab.domain.repository.PlantRepository;
import com.mylian.growtab.domain.repository.UserPlantRepository;
import com.mylian.growtab.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlantRepository plantRepository;

    @Autowired
    private UserPlantRepository userPlantRepository;

    @MockitoBean
    private Client clickHouseClient;

    @MockitoBean
    private GoogleOAuthClient googleOAuthClient;

    @BeforeEach
    void setUp() {
        userPlantRepository.deleteAll();
        userRepository.deleteAll();

        if (plantRepository.findById(1).isEmpty()) {
            plantRepository.save(Plant.builder()
                    .name("Sunflower")
                    .growthDifficulty(BigDecimal.ONE)
                    .maxStages(4)
                    .createdAt(Instant.now())
                    .build());
        }
    }

    @Test
    void registerNewUserReturnsTokenAndCreatesAccount() throws Exception {
        when(googleOAuthClient.exchangeCodeForUserInfo("valid-code", "pkce-verifier-123"))
                .thenReturn(new GoogleUserInfo("google-123", "sasha@gmail.com", "Sasha"));

        mockMvc.perform(post("/api/v1/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "valid-code",
                                  "code_verifier": "pkce-verifier-123",
                                  "device_id": "ext-1",
                                  "timezone": "Europe/Kyiv",
                                  "consent": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.is_new_user").value(true))
                .andExpect(jsonPath("$.user.email").value("sasha@gmail.com"))
                .andExpect(jsonPath("$.user.nickname").value("Sasha"))
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.user.timezone").value("Europe/Kyiv"))
                .andExpect(jsonPath("$.user.solar_points").doesNotExist());

        User saved = userRepository.findByGoogleId("google-123").orElseThrow();
        assertThat(saved.getActiveDeviceId()).isEqualTo("ext-1");
        assertThat(saved.getConsentAcceptedAt()).isNotNull();
        List<UserPlant> plants = userPlantRepository.findByUserId(saved.getId());
        assertThat(plants).hasSize(1);
        assertThat(plants.getFirst().getCurrentStage()).isEqualTo(1);
        assertThat(plants.getFirst().getHealthStatus()).isEqualTo(PlantHealthStatus.HAPPY);
        assertThat(plants.getFirst().getLastActiveAt()).isEqualTo(saved.getCreatedAt());
    }

    @Test
    void registerNewUserWithoutConsentReturns400() throws Exception {
        when(googleOAuthClient.exchangeCodeForUserInfo("valid-code", null))
                .thenReturn(new GoogleUserInfo("google-123", "sasha@gmail.com", "Sasha"));

        mockMvc.perform(post("/api/v1/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "valid-code",
                                  "consent": false
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("CONSENT_REQUIRED"));
    }

    @Test
    void registerNewUserWithInvalidTimezoneReturns400() throws Exception {
        when(googleOAuthClient.exchangeCodeForUserInfo("valid-code", null))
                .thenReturn(new GoogleUserInfo("google-123", "sasha@gmail.com", "Sasha"));

        mockMvc.perform(post("/api/v1/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "valid-code",
                                  "timezone": "Mars/Phobos",
                                  "consent": true
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_TIMEZONE"));
    }

    @Test
    void existingUserSignInFromWebKeepsActiveDeviceId() throws Exception {
        when(googleOAuthClient.exchangeCodeForUserInfo("code-1", null))
                .thenReturn(new GoogleUserInfo("google-123", "sasha@gmail.com", "Sasha"));
        when(googleOAuthClient.exchangeCodeForUserInfo("code-2", null))
                .thenReturn(new GoogleUserInfo("google-123", "sasha@gmail.com", "Sasha"));

        // First sign-in from Chrome extension sets active_device_id
        mockMvc.perform(post("/api/v1/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "code-1",
                                  "device_id": "ext-1",
                                  "consent": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_new_user").value(true));

        // Second sign-in from web app (no device_id, no consent needed)
        mockMvc.perform(post("/api/v1/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "code-2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_new_user").value(false))
                .andExpect(jsonPath("$.access_token").isNotEmpty());

        User user = userRepository.findByGoogleId("google-123").orElseThrow();
        assertThat(user.getActiveDeviceId()).isEqualTo("ext-1");
        assertThat(userPlantRepository.findByUserId(user.getId())).hasSize(1);
    }

    @Test
    void invalidGoogleCodeReturns401() throws Exception {
        when(googleOAuthClient.exchangeCodeForUserInfo("bad-code", null))
                .thenThrow(new ApiException(ErrorCode.INVALID_GOOGLE_CODE, "Invalid Google authorization code"));

        mockMvc.perform(post("/api/v1/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "bad-code",
                                  "consent": true
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("INVALID_GOOGLE_CODE"));
    }

    @Test
    void blankCodeReturns400ValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void devEndpointIsUnavailableOutsideDevProfile() throws Exception {
        mockMvc.perform(post("/api/v1/auth/dev")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "dev@growtab.local"
                                }
                                """))
                .andExpect(status().is5xxServerError());
    }
}
