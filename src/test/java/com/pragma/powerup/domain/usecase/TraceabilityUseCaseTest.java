package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.InvalidTraceabilityDataException;
import com.pragma.powerup.domain.exception.OrderNotFromClientException;
import com.pragma.powerup.domain.exception.TraceabilityNotFoundException;
import com.pragma.powerup.domain.model.TraceabilityModel;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import com.pragma.powerup.domain.validation.TraceabilityValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.pragma.powerup.domain.util.TraceabilityConstants.NEW_STATUS_REQUIRED_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.ORDER_NOT_FROM_CLIENT_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.TRACEABILITY_NOT_FOUND_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceabilityUseCaseTest {

    private static final Long ORDER_ID = 100L;
    private static final Long CLIENT_ID = 7L;
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-03T15:00:00Z"), ZoneOffset.UTC);

    @Mock
    private ITraceabilityPersistencePort traceabilityPersistencePort;

    @Mock
    private TraceabilityValidator traceabilityValidator;

    private TraceabilityUseCase traceabilityUseCase;

    @BeforeEach
    void setUp() {
        traceabilityUseCase = new TraceabilityUseCase(traceabilityPersistencePort,
                traceabilityValidator, FIXED_CLOCK);
    }

    private TraceabilityModel logOf(Long clientId) {
        TraceabilityModel model = new TraceabilityModel();
        model.setOrderId(ORDER_ID);
        model.setClientId(clientId);
        model.setRestaurantId(10L);
        model.setNewStatus("PENDING");
        return model;
    }

    @Test
    void saveTraceabilityShouldValidateSetTheDateAndPersistWhenDateIsMissing() {
        TraceabilityModel model = logOf(CLIENT_ID);

        traceabilityUseCase.saveTraceability(model);

        assertEquals(LocalDateTime.of(2026, 12, 3, 15, 0), model.getDate());
        var order = inOrder(traceabilityValidator, traceabilityPersistencePort);
        order.verify(traceabilityValidator).validate(model);
        order.verify(traceabilityPersistencePort).saveTraceability(model);
    }

    @Test
    void saveTraceabilityShouldKeepTheDateWhenItIsAlreadySet() {
        TraceabilityModel model = logOf(CLIENT_ID);
        LocalDateTime date = LocalDateTime.of(2026, 1, 1, 8, 30);
        model.setDate(date);

        traceabilityUseCase.saveTraceability(model);

        assertEquals(date, model.getDate());
        verify(traceabilityPersistencePort).saveTraceability(model);
    }

    @Test
    void saveTraceabilityShouldNotPersistWhenValidationFails() {
        TraceabilityModel model = logOf(CLIENT_ID);
        doThrow(new InvalidTraceabilityDataException(NEW_STATUS_REQUIRED_MESSAGE))
                .when(traceabilityValidator).validate(model);

        InvalidTraceabilityDataException ex = assertThrows(InvalidTraceabilityDataException.class,
                () -> traceabilityUseCase.saveTraceability(model));

        assertEquals(NEW_STATUS_REQUIRED_MESSAGE, ex.getMessage());
        verify(traceabilityPersistencePort, never()).saveTraceability(any());
    }

    @Test
    void getOrderTraceabilityShouldReturnTheLogsWhenTheOrderBelongsToTheClient() {
        List<TraceabilityModel> logs = List.of(logOf(CLIENT_ID), logOf(CLIENT_ID));
        when(traceabilityPersistencePort.findByOrderId(ORDER_ID)).thenReturn(logs);

        List<TraceabilityModel> result = traceabilityUseCase.getOrderTraceability(ORDER_ID, CLIENT_ID);

        assertSame(logs, result);
    }

    @Test
    void getOrderTraceabilityShouldThrowNotFoundWhenThereAreNoLogs() {
        when(traceabilityPersistencePort.findByOrderId(ORDER_ID)).thenReturn(List.of());

        TraceabilityNotFoundException ex = assertThrows(TraceabilityNotFoundException.class,
                () -> traceabilityUseCase.getOrderTraceability(ORDER_ID, CLIENT_ID));

        assertEquals(TRACEABILITY_NOT_FOUND_MESSAGE, ex.getMessage());
    }

    @Test
    void getOrderTraceabilityShouldThrowWhenTheOrderBelongsToAnotherClient() {
        when(traceabilityPersistencePort.findByOrderId(ORDER_ID)).thenReturn(List.of(logOf(99L)));

        OrderNotFromClientException ex = assertThrows(OrderNotFromClientException.class,
                () -> traceabilityUseCase.getOrderTraceability(ORDER_ID, CLIENT_ID));

        assertEquals(ORDER_NOT_FROM_CLIENT_MESSAGE, ex.getMessage());
    }
}
