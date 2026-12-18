package com.mylian.growtab.security;

import com.clickhouse.client.api.Client;
import com.mylian.growtab.common.security.AuthenticatedUser;
import com.mylian.growtab.common.security.JwtService;
import com.mylian.growtab.common.security.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(SecurityTest.TestController.class)
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private Client clickHouseClient;

    @RestController
    static class TestController {

        @GetMapping("/api/v1/auth/test-public")
        String publicEndpoint() {
            return "public-ok";
        }

        @GetMapping("/api/v1/test/me")
        String userEndpoint(@AuthenticationPrincipal AuthenticatedUser user) {
            return user.userId() + ":" + user.role();
        }

        @GetMapping("/api/v1/admin/test-admin")
        String adminEndpoint() {
            return "admin-ok";
        }
    }

    @Test
    void publicEndpointAccessibleWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/auth/test-public"))
                .andExpect(status().isOk())
                .andExpect(content().string("public-ok"));
    }

    @Test
    void protectedEndpointWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/test/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void protectedEndpointWithInvalidTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/test/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.token.here"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void protectedEndpointWithValidUserTokenReturns200() throws Exception {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, Role.USER);

        mockMvc.perform(get("/api/v1/test/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string(userId + ":USER"));
    }

    @Test
    void adminEndpointWithUserTokenReturns403() throws Exception {
        String userToken = jwtService.generateToken(UUID.randomUUID(), Role.USER);

        mockMvc.perform(get("/api/v1/admin/test-admin")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));
    }

    @Test
    void adminEndpointWithAdminTokenReturns200() throws Exception {
        String adminToken = jwtService.generateToken(UUID.randomUUID(), Role.ADMIN);

        mockMvc.perform(get("/api/v1/admin/test-admin")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().string("admin-ok"));
    }
}