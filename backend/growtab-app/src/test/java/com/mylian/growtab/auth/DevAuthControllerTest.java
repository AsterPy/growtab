package com.mylian.growtab.auth;

import com.clickhouse.client.api.Client;
import com.mylian.growtab.common.security.AuthenticatedUser;
import com.mylian.growtab.common.security.JwtService;
import com.mylian.growtab.common.security.Role;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class DevAuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlantRepository plantRepository;

    @Autowired
    private UserPlantRepository userPlantRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private Client clickHouseClient;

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
    void devSignInCreatesUserWithStarterPlant() throws Exception {
        mockMvc.perform(post("/api/v1/auth/dev")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "dev@growtab.local",
                                  "timezone": "Europe/Kyiv"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.is_new_user").value(true))
                .andExpect(jsonPath("$.user.email").value("dev@growtab.local"))
                .andExpect(jsonPath("$.user.nickname").value("dev"))
                .andExpect(jsonPath("$.user.role").value("USER"));

        User saved = userRepository.findByEmail("dev@growtab.local").orElseThrow();
        List<UserPlant> plants = userPlantRepository.findByUserId(saved.getId());
        assertThat(plants).hasSize(1);
        assertThat(plants.getFirst().getCurrentStage()).isEqualTo(1);
        assertThat(plants.getFirst().getHealthStatus()).isEqualTo(PlantHealthStatus.HAPPY);
    }

    @Test
    void devSignInCreatesAdminWithAdminToken() throws Exception {
        String responseJson = mockMvc.perform(post("/api/v1/auth/dev")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "admin@growtab.local",
                                  "role": "ADMIN"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_new_user").value(true))
                .andExpect(jsonPath("$.user.role").value("ADMIN"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        AuthResponse response = objectMapper.readValue(responseJson, AuthResponse.class);
        AuthenticatedUser parsed = jwtService.parseToken(response.accessToken()).orElseThrow();
        assertThat(parsed.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void devSignInExistingUserDoesNotCreateSecondPlant() throws Exception {
        mockMvc.perform(post("/api/v1/auth/dev")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "dev@growtab.local"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_new_user").value(true));

        mockMvc.perform(post("/api/v1/auth/dev")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "dev@growtab.local",
                                  "role": "ADMIN"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_new_user").value(false))
                .andExpect(jsonPath("$.user.role").value("ADMIN"));

        User user = userRepository.findByEmail("dev@growtab.local").orElseThrow();
        assertThat(userPlantRepository.findByUserId(user.getId())).hasSize(1);
    }
}
