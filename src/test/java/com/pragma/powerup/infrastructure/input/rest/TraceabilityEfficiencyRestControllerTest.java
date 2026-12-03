package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.response.EmployeeRankingResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.handler.ITraceabilityEfficiencyHandler;
import com.pragma.powerup.domain.exception.NotRestaurantOwnerException;
import com.pragma.powerup.domain.exception.PlazaServiceUnavailableException;
import com.pragma.powerup.domain.exception.RestaurantNotFoundException;
import com.pragma.powerup.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static com.pragma.powerup.domain.util.TraceabilityConstants.NOT_RESTAURANT_OWNER_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.PLAZA_SERVICE_UNAVAILABLE_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.RESTAURANT_NOT_FOUND_MESSAGE;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TraceabilityEfficiencyRestControllerTest {

    private static final String ORDERS_URL = "/api/v1/traceability/restaurant/10/efficiency/orders";
    private static final String EMPLOYEES_URL = "/api/v1/traceability/restaurant/10/efficiency/employees";

    @Mock
    private ITraceabilityEfficiencyHandler traceabilityEfficiencyHandler;

    @InjectMocks
    private TraceabilityEfficiencyRestController traceabilityEfficiencyRestController;

    private MockMvc mockMvc;

    private Authentication ownerAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "owner@gmail.com", null, List.of(new SimpleGrantedAuthority("ROLE_OWNER")));
        authentication.setDetails(1L);
        return authentication;
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(traceabilityEfficiencyRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
    }

    @Test
    void getOrdersEfficiencyShouldReturn200WithTheDurationOfEachOrder() throws Exception {
        OrderEfficiencyResponseDto order = new OrderEfficiencyResponseDto();
        order.setOrderId(100L);
        order.setEmployeeId(30L);
        order.setStartDate(LocalDateTime.of(2026, 12, 3, 10, 0));
        order.setEndDate(LocalDateTime.of(2026, 12, 3, 10, 10));
        order.setDurationSeconds(600L);
        when(traceabilityEfficiencyHandler.getOrdersEfficiency(10L, 1L)).thenReturn(List.of(order));

        mockMvc.perform(get(ORDERS_URL).principal(ownerAuthentication()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].orderId").value(100))
                .andExpect(jsonPath("$[0].employeeId").value(30))
                .andExpect(jsonPath("$[0].durationSeconds").value(600));
    }

    @Test
    void getOrdersEfficiencyShouldReturn403WhenTheRequesterIsNotTheOwner() throws Exception {
        when(traceabilityEfficiencyHandler.getOrdersEfficiency(10L, 1L))
                .thenThrow(new NotRestaurantOwnerException(NOT_RESTAURANT_OWNER_MESSAGE));

        mockMvc.perform(get(ORDERS_URL).principal(ownerAuthentication()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(NOT_RESTAURANT_OWNER_MESSAGE));
    }

    @Test
    void getOrdersEfficiencyShouldReturn404WhenTheRestaurantDoesNotExist() throws Exception {
        when(traceabilityEfficiencyHandler.getOrdersEfficiency(10L, 1L))
                .thenThrow(new RestaurantNotFoundException(RESTAURANT_NOT_FOUND_MESSAGE));

        mockMvc.perform(get(ORDERS_URL).principal(ownerAuthentication()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(RESTAURANT_NOT_FOUND_MESSAGE));
    }

    @Test
    void getOrdersEfficiencyShouldReturn503WhenPlazaIsUnavailable() throws Exception {
        when(traceabilityEfficiencyHandler.getOrdersEfficiency(10L, 1L))
                .thenThrow(new PlazaServiceUnavailableException(PLAZA_SERVICE_UNAVAILABLE_MESSAGE));

        mockMvc.perform(get(ORDERS_URL).principal(ownerAuthentication()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(PLAZA_SERVICE_UNAVAILABLE_MESSAGE));
    }

    @Test
    void getEmployeeRankingShouldReturn200WithTheRanking() throws Exception {
        EmployeeRankingResponseDto first = new EmployeeRankingResponseDto();
        first.setPosition(1);
        first.setEmployeeId(31L);
        first.setAverageSeconds(300L);
        first.setOrdersCount(2L);
        when(traceabilityEfficiencyHandler.getEmployeeRanking(10L, 1L)).thenReturn(List.of(first));

        mockMvc.perform(get(EMPLOYEES_URL).principal(ownerAuthentication()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[0].employeeId").value(31))
                .andExpect(jsonPath("$[0].averageSeconds").value(300))
                .andExpect(jsonPath("$[0].ordersCount").value(2));
    }

    @Test
    void getEmployeeRankingShouldReturn403WhenTheRequesterIsNotTheOwner() throws Exception {
        when(traceabilityEfficiencyHandler.getEmployeeRanking(10L, 1L))
                .thenThrow(new NotRestaurantOwnerException(NOT_RESTAURANT_OWNER_MESSAGE));

        mockMvc.perform(get(EMPLOYEES_URL).principal(ownerAuthentication()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(NOT_RESTAURANT_OWNER_MESSAGE));
    }
}
