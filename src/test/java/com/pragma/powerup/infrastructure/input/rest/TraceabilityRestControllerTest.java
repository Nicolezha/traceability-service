package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.request.TraceabilityRequestDto;
import com.pragma.powerup.application.dto.response.TraceabilityResponseDto;
import com.pragma.powerup.application.handler.ITraceabilityHandler;
import com.pragma.powerup.domain.exception.InvalidTraceabilityDataException;
import com.pragma.powerup.domain.exception.OrderNotFromClientException;
import com.pragma.powerup.domain.exception.TraceabilityNotFoundException;
import com.pragma.powerup.domain.exception.TraceabilityPersistenceException;
import com.pragma.powerup.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static com.pragma.powerup.domain.util.TraceabilityConstants.ORDER_NOT_FROM_CLIENT_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.ORDER_ID_REQUIRED_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.TRACEABILITY_NOT_FOUND_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.TRACEABILITY_PERSISTENCE_ERROR_MESSAGE;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TraceabilityRestControllerTest {

    private static final String URL = "/api/v1/traceability";

    private static final String VALID_BODY = """
            {
              "orderId": 100,
              "clientId": 7,
              "restaurantId": 10,
              "newStatus": "PENDING"
            }
            """;

    @Mock
    private ITraceabilityHandler traceabilityHandler;

    @InjectMocks
    private TraceabilityRestController traceabilityRestController;

    private MockMvc mockMvc;

    private Authentication authenticatedAs(Long userId) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "client@gmail.com", null, List.of(new SimpleGrantedAuthority("ROLE_CLIENT")));
        authentication.setDetails(userId);
        return authentication;
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(traceabilityRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
    }

    @Test
    void saveTraceabilityShouldReturn201AndPassTheBodyToTheHandler() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated());

        ArgumentCaptor<TraceabilityRequestDto> captor = ArgumentCaptor.forClass(TraceabilityRequestDto.class);
        verify(traceabilityHandler).saveTraceability(captor.capture());
        TraceabilityRequestDto sent = captor.getValue();
        assertEquals(100L, sent.getOrderId());
        assertEquals(7L, sent.getClientId());
        assertEquals(10L, sent.getRestaurantId());
        assertEquals("PENDING", sent.getNewStatus());
        assertNull(sent.getEmployeeId());
        assertNull(sent.getPreviousStatus());
    }

    @Test
    void saveTraceabilityShouldReturn400WhenNewStatusIsBlank() throws Exception {
        String body = """
                { "orderId": 100, "clientId": 7, "restaurantId": 10, "newStatus": "" }
                """;

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("newStatus")));

        verifyNoInteractions(traceabilityHandler);
    }

    @Test
    void saveTraceabilityShouldReturn400WhenOrderIdIsMissing() throws Exception {
        String body = """
                { "clientId": 7, "restaurantId": 10, "newStatus": "PENDING" }
                """;

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("orderId")));

        verifyNoInteractions(traceabilityHandler);
    }

    @Test
    void saveTraceabilityShouldReturn400WhenDomainValidationFails() throws Exception {
        doThrow(new InvalidTraceabilityDataException(ORDER_ID_REQUIRED_MESSAGE))
                .when(traceabilityHandler).saveTraceability(any(TraceabilityRequestDto.class));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ORDER_ID_REQUIRED_MESSAGE));
    }

    @Test
    void saveTraceabilityShouldReturn503WhenPersistenceFails() throws Exception {
        doThrow(new TraceabilityPersistenceException(TRACEABILITY_PERSISTENCE_ERROR_MESSAGE))
                .when(traceabilityHandler).saveTraceability(any(TraceabilityRequestDto.class));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(TRACEABILITY_PERSISTENCE_ERROR_MESSAGE));
    }

    @Test
    void getOrderTraceabilityShouldReturn200WithTheLogsOfTheOrder() throws Exception {
        TraceabilityResponseDto first = new TraceabilityResponseDto();
        first.setOrderId(100L);
        first.setClientId(7L);
        first.setRestaurantId(10L);
        first.setNewStatus("PENDING");
        first.setDate(LocalDateTime.of(2026, 12, 3, 10, 0));
        TraceabilityResponseDto second = new TraceabilityResponseDto();
        second.setOrderId(100L);
        second.setPreviousStatus("PENDING");
        second.setNewStatus("IN_PREPARATION");
        second.setEmployeeId(30L);
        when(traceabilityHandler.getOrderTraceability(100L, 7L)).thenReturn(List.of(first, second));

        mockMvc.perform(get(URL + "/100").principal(authenticatedAs(7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].newStatus").value("PENDING"))
                .andExpect(jsonPath("$[1].previousStatus").value("PENDING"))
                .andExpect(jsonPath("$[1].employeeId").value(30));
    }

    @Test
    void getOrderTraceabilityShouldReturn404WhenThereAreNoLogs() throws Exception {
        when(traceabilityHandler.getOrderTraceability(100L, 7L))
                .thenThrow(new TraceabilityNotFoundException(TRACEABILITY_NOT_FOUND_MESSAGE));

        mockMvc.perform(get(URL + "/100").principal(authenticatedAs(7L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(TRACEABILITY_NOT_FOUND_MESSAGE));
    }

    @Test
    void getOrderTraceabilityShouldReturn403WhenTheOrderBelongsToAnotherClient() throws Exception {
        when(traceabilityHandler.getOrderTraceability(100L, 7L))
                .thenThrow(new OrderNotFromClientException(ORDER_NOT_FROM_CLIENT_MESSAGE));

        mockMvc.perform(get(URL + "/100").principal(authenticatedAs(7L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(ORDER_NOT_FROM_CLIENT_MESSAGE));
    }
}
