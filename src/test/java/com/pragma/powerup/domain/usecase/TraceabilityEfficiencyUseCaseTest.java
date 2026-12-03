package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.exception.NotRestaurantOwnerException;
import com.pragma.powerup.domain.exception.PlazaServiceUnavailableException;
import com.pragma.powerup.domain.exception.RestaurantNotFoundException;
import com.pragma.powerup.domain.model.EmployeeRankingModel;
import com.pragma.powerup.domain.model.OrderEfficiencyModel;
import com.pragma.powerup.domain.model.TraceabilityModel;
import com.pragma.powerup.domain.spi.IRestaurantClientPort;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.pragma.powerup.domain.util.TraceabilityConstants.NOT_RESTAURANT_OWNER_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.PLAZA_SERVICE_UNAVAILABLE_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.RESTAURANT_NOT_FOUND_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceabilityEfficiencyUseCaseTest {

    private static final Long RESTAURANT_ID = 10L;
    private static final Long OWNER_ID = 1L;
    private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 3, 10, 0, 0);

    @Mock
    private ITraceabilityPersistencePort traceabilityPersistencePort;

    @Mock
    private IRestaurantClientPort restaurantClientPort;

    @InjectMocks
    private TraceabilityEfficiencyUseCase traceabilityEfficiencyUseCase;

    private TraceabilityModel log(Long orderId, String previous, String status, Long employeeId, int minutes) {
        TraceabilityModel log = new TraceabilityModel();
        log.setOrderId(orderId);
        log.setClientId(7L);
        log.setRestaurantId(RESTAURANT_ID);
        log.setEmployeeId(employeeId);
        log.setPreviousStatus(previous);
        log.setNewStatus(status);
        log.setDate(BASE.plusMinutes(minutes));
        return log;
    }

    /** Full life of an order: PENDING at minute 0 and DELIVERED after {@code minutes} minutes. */
    private List<TraceabilityModel> deliveredOrder(Long orderId, Long employeeId, int minutes) {
        return List.of(
                log(orderId, null, "PENDING", null, 0),
                log(orderId, "PENDING", "IN_PREPARATION", employeeId, 1),
                log(orderId, "IN_PREPARATION", "READY", employeeId, minutes - 1),
                log(orderId, "READY", "DELIVERED", employeeId, minutes));
    }

    private void givenOwner(Long ownerId) {
        when(restaurantClientPort.getRestaurantOwnerId(RESTAURANT_ID)).thenReturn(ownerId);
    }

    @SafeVarargs
    private void givenLogs(List<TraceabilityModel>... groups) {
        List<TraceabilityModel> all = new ArrayList<>();
        for (List<TraceabilityModel> group : groups) {
            all.addAll(group);
        }
        when(traceabilityPersistencePort.findByRestaurantId(RESTAURANT_ID)).thenReturn(all);
    }

    @Test
    void getOrdersEfficiencyShouldReturnTheTimeBetweenPendingAndDeliveredOfEachOrder() {
        givenOwner(OWNER_ID);
        givenLogs(deliveredOrder(2L, 31L, 20), deliveredOrder(1L, 30L, 10));

        List<OrderEfficiencyModel> result = traceabilityEfficiencyUseCase.getOrdersEfficiency(RESTAURANT_ID, OWNER_ID);

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getOrderId());
        assertEquals(30L, result.get(0).getEmployeeId());
        assertEquals(BASE, result.get(0).getStartDate());
        assertEquals(BASE.plusMinutes(10), result.get(0).getEndDate());
        assertEquals(600L, result.get(0).getDurationSeconds());
        assertEquals(2L, result.get(1).getOrderId());
        assertEquals(1200L, result.get(1).getDurationSeconds());
    }

    @Test
    void getOrdersEfficiencyShouldIgnoreOrdersThatAreNotDeliveredYet() {
        givenOwner(OWNER_ID);
        givenLogs(deliveredOrder(1L, 30L, 10),
                List.of(log(2L, null, "PENDING", null, 0)),
                List.of(log(3L, null, "PENDING", null, 0), log(3L, "PENDING", "CANCELLED", null, 2)),
                List.of(log(4L, null, "PENDING", null, 0), log(4L, "PENDING", "IN_PREPARATION", 30L, 3)));

        List<OrderEfficiencyModel> result = traceabilityEfficiencyUseCase.getOrdersEfficiency(RESTAURANT_ID, OWNER_ID);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getOrderId());
    }

    @Test
    void getOrdersEfficiencyShouldIgnoreAnOrderWithoutItsPendingLog() {
        givenOwner(OWNER_ID);
        givenLogs(List.of(log(1L, "READY", "DELIVERED", 30L, 10)));

        assertTrue(traceabilityEfficiencyUseCase.getOrdersEfficiency(RESTAURANT_ID, OWNER_ID).isEmpty());
    }

    @Test
    void getOrdersEfficiencyShouldReturnAnEmptyListWhenTheRestaurantHasNoLogs() {
        givenOwner(OWNER_ID);
        when(traceabilityPersistencePort.findByRestaurantId(RESTAURANT_ID)).thenReturn(List.of());

        assertTrue(traceabilityEfficiencyUseCase.getOrdersEfficiency(RESTAURANT_ID, OWNER_ID).isEmpty());
    }

    @Test
    void getOrdersEfficiencyShouldNeverReturnANegativeDuration() {
        givenOwner(OWNER_ID);
        when(traceabilityPersistencePort.findByRestaurantId(RESTAURANT_ID)).thenReturn(List.of(
                log(1L, null, "PENDING", null, 10),
                log(1L, "READY", "DELIVERED", 30L, 5)));

        List<OrderEfficiencyModel> result = traceabilityEfficiencyUseCase.getOrdersEfficiency(RESTAURANT_ID, OWNER_ID);

        assertEquals(0L, result.get(0).getDurationSeconds());
    }

    @Test
    void getOrdersEfficiencyShouldThrowWhenTheRequesterIsNotTheOwner() {
        givenOwner(99L);

        NotRestaurantOwnerException ex = assertThrows(NotRestaurantOwnerException.class,
                () -> traceabilityEfficiencyUseCase.getOrdersEfficiency(RESTAURANT_ID, OWNER_ID));

        assertEquals(NOT_RESTAURANT_OWNER_MESSAGE, ex.getMessage());
        verifyNoInteractions(traceabilityPersistencePort);
    }

    @Test
    void getOrdersEfficiencyShouldPropagateRestaurantNotFound() {
        when(restaurantClientPort.getRestaurantOwnerId(RESTAURANT_ID))
                .thenThrow(new RestaurantNotFoundException(RESTAURANT_NOT_FOUND_MESSAGE));

        assertThrows(RestaurantNotFoundException.class,
                () -> traceabilityEfficiencyUseCase.getOrdersEfficiency(RESTAURANT_ID, OWNER_ID));

        verifyNoInteractions(traceabilityPersistencePort);
    }

    @Test
    void getOrdersEfficiencyShouldPropagateWhenPlazaIsUnavailable() {
        when(restaurantClientPort.getRestaurantOwnerId(RESTAURANT_ID))
                .thenThrow(new PlazaServiceUnavailableException(PLAZA_SERVICE_UNAVAILABLE_MESSAGE));

        assertThrows(PlazaServiceUnavailableException.class,
                () -> traceabilityEfficiencyUseCase.getOrdersEfficiency(RESTAURANT_ID, OWNER_ID));
    }

    @Test
    void getEmployeeRankingShouldOrderEmployeesFromFastestToSlowestByAverageTime() {
        givenOwner(OWNER_ID);
        givenLogs(deliveredOrder(1L, 30L, 10),
                deliveredOrder(2L, 30L, 20),
                deliveredOrder(3L, 31L, 5),
                deliveredOrder(4L, 32L, 40));

        List<EmployeeRankingModel> result = traceabilityEfficiencyUseCase.getEmployeeRanking(RESTAURANT_ID, OWNER_ID);

        assertEquals(3, result.size());
        assertEquals(1, result.get(0).getPosition());
        assertEquals(31L, result.get(0).getEmployeeId());
        assertEquals(300L, result.get(0).getAverageSeconds());
        assertEquals(1L, result.get(0).getOrdersCount());
        assertEquals(2, result.get(1).getPosition());
        assertEquals(30L, result.get(1).getEmployeeId());
        assertEquals(900L, result.get(1).getAverageSeconds());
        assertEquals(2L, result.get(1).getOrdersCount());
        assertEquals(3, result.get(2).getPosition());
        assertEquals(32L, result.get(2).getEmployeeId());
        assertEquals(2400L, result.get(2).getAverageSeconds());
    }

    @Test
    void getEmployeeRankingShouldBreakTiesByEmployeeId() {
        givenOwner(OWNER_ID);
        givenLogs(deliveredOrder(1L, 32L, 10), deliveredOrder(2L, 31L, 10));

        List<EmployeeRankingModel> result = traceabilityEfficiencyUseCase.getEmployeeRanking(RESTAURANT_ID, OWNER_ID);

        assertEquals(31L, result.get(0).getEmployeeId());
        assertEquals(32L, result.get(1).getEmployeeId());
    }

    @Test
    void getEmployeeRankingShouldIgnoreDeliveredOrdersWithoutEmployee() {
        givenOwner(OWNER_ID);
        givenLogs(List.of(log(1L, null, "PENDING", null, 0), log(1L, "READY", "DELIVERED", null, 10)));

        assertTrue(traceabilityEfficiencyUseCase.getEmployeeRanking(RESTAURANT_ID, OWNER_ID).isEmpty());
    }

    @Test
    void getEmployeeRankingShouldThrowWhenTheRequesterIsNotTheOwner() {
        givenOwner(99L);

        NotRestaurantOwnerException ex = assertThrows(NotRestaurantOwnerException.class,
                () -> traceabilityEfficiencyUseCase.getEmployeeRanking(RESTAURANT_ID, OWNER_ID));

        assertEquals(NOT_RESTAURANT_OWNER_MESSAGE, ex.getMessage());
        verifyNoInteractions(traceabilityPersistencePort);
    }

    @Test
    void getEmployeeRankingShouldCheckTheOwnerOfTheRequestedRestaurant() {
        givenOwner(OWNER_ID);
        when(traceabilityPersistencePort.findByRestaurantId(RESTAURANT_ID)).thenReturn(List.of());

        traceabilityEfficiencyUseCase.getEmployeeRanking(RESTAURANT_ID, OWNER_ID);

        verify(restaurantClientPort).getRestaurantOwnerId(RESTAURANT_ID);
    }
}
