package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.application.dto.response.TraceabilityResponseDto;
import com.pragma.powerup.application.handler.ITraceabilityEfficiencyHandler;
import com.pragma.powerup.application.handler.ITraceabilityHandler;
import com.pragma.powerup.infrastructure.input.rest.TraceabilityEfficiencyRestController;
import com.pragma.powerup.infrastructure.input.rest.TraceabilityRestController;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {TraceabilityRestController.class, TraceabilityEfficiencyRestController.class}, properties = "jwt.secret=" + SecurityConfigTest.SECRET)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    static final String SECRET = "test-secret-key-with-at-least-32-bytes-length";
    private static final String URL = "/api/v1/traceability";
    private static final String EFFICIENCY_URL = "/api/v1/traceability/restaurant/10/efficiency";
    private static final String BODY = """
            { "orderId": 100, "clientId": 7, "restaurantId": 10, "newStatus": "PENDING" }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ITraceabilityHandler traceabilityHandler;

    @MockitoBean
    private ITraceabilityEfficiencyHandler traceabilityEfficiencyHandler;

    private String bearer(String role) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        String token = Jwts.builder()
                .subject(role.toLowerCase() + "@gmail.com")
                .claim("userId", 7L)
                .claim("role", role)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + 3_600_000L))
                .signWith(key)
                .compact();
        return "Bearer " + token;
    }

    @Test
    void postShouldReturn401WithoutToken() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(traceabilityHandler);
    }

    @Test
    void postShouldReturn201ForAnyAuthenticatedRole() throws Exception {
        for (String role : List.of("CLIENT", "EMPLOYEE", "OWNER")) {
            mockMvc.perform(post(URL).header(HttpHeaders.AUTHORIZATION, bearer(role))
                            .contentType(MediaType.APPLICATION_JSON).content(BODY))
                    .andExpect(status().isCreated());
        }
    }

    @Test
    void getShouldReturn401WithoutToken() throws Exception {
        mockMvc.perform(get(URL + "/100"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(traceabilityHandler);
    }

    @Test
    void getShouldReturn401WhenTheTokenIsInvalid() throws Exception {
        mockMvc.perform(get(URL + "/100").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getShouldReturn200ForAClient() throws Exception {
        when(traceabilityHandler.getOrderTraceability(100L, 7L))
                .thenReturn(List.of(new TraceabilityResponseDto()));

        mockMvc.perform(get(URL + "/100").header(HttpHeaders.AUTHORIZATION, bearer("CLIENT")))
                .andExpect(status().isOk());

        verify(traceabilityHandler).getOrderTraceability(100L, 7L);
    }

    @Test
    void getShouldReturn403ForNonClientRoles() throws Exception {
        for (String role : List.of("EMPLOYEE", "OWNER", "ADMIN")) {
            mockMvc.perform(get(URL + "/100").header(HttpHeaders.AUTHORIZATION, bearer(role)))
                    .andExpect(status().isForbidden());
        }

        verifyNoInteractions(traceabilityHandler);
    }

    @Test
    void efficiencyShouldReturn401WithoutToken() throws Exception {
        mockMvc.perform(get(EFFICIENCY_URL + "/orders"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get(EFFICIENCY_URL + "/employees"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(traceabilityEfficiencyHandler);
    }

    @Test
    void efficiencyShouldReturn200ForAnOwner() throws Exception {
        mockMvc.perform(get(EFFICIENCY_URL + "/orders").header(HttpHeaders.AUTHORIZATION, bearer("OWNER")))
                .andExpect(status().isOk());
        mockMvc.perform(get(EFFICIENCY_URL + "/employees").header(HttpHeaders.AUTHORIZATION, bearer("OWNER")))
                .andExpect(status().isOk());

        verify(traceabilityEfficiencyHandler).getOrdersEfficiency(10L, 7L);
        verify(traceabilityEfficiencyHandler).getEmployeeRanking(10L, 7L);
    }

    @Test
    void efficiencyShouldReturn403ForNonOwnerRoles() throws Exception {
        for (String role : List.of("CLIENT", "EMPLOYEE", "ADMIN")) {
            mockMvc.perform(get(EFFICIENCY_URL + "/orders").header(HttpHeaders.AUTHORIZATION, bearer(role)))
                    .andExpect(status().isForbidden());
            mockMvc.perform(get(EFFICIENCY_URL + "/employees").header(HttpHeaders.AUTHORIZATION, bearer(role)))
                    .andExpect(status().isForbidden());
        }

        verifyNoInteractions(traceabilityEfficiencyHandler);
    }
}
