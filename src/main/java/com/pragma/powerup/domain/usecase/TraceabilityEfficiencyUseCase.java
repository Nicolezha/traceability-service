package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.ITraceabilityEfficiencyServicePort;
import com.pragma.powerup.domain.exception.NotRestaurantOwnerException;
import com.pragma.powerup.domain.model.EmployeeRankingModel;
import com.pragma.powerup.domain.model.OrderEfficiencyModel;
import com.pragma.powerup.domain.model.TraceabilityModel;
import com.pragma.powerup.domain.spi.IRestaurantClientPort;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.pragma.powerup.domain.util.TraceabilityConstants.NOT_RESTAURANT_OWNER_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.STATUS_DELIVERED;
import static com.pragma.powerup.domain.util.TraceabilityConstants.STATUS_PENDING;

public class TraceabilityEfficiencyUseCase implements ITraceabilityEfficiencyServicePort {

    private final ITraceabilityPersistencePort traceabilityPersistencePort;
    private final IRestaurantClientPort restaurantClientPort;

    public TraceabilityEfficiencyUseCase(ITraceabilityPersistencePort traceabilityPersistencePort,
                                         IRestaurantClientPort restaurantClientPort) {
        this.traceabilityPersistencePort = traceabilityPersistencePort;
        this.restaurantClientPort = restaurantClientPort;
    }

    @Override
    public List<OrderEfficiencyModel> getOrdersEfficiency(Long restaurantId, Long ownerId) {
        validateOwner(restaurantId, ownerId);
        return calculateOrdersEfficiency(restaurantId);
    }

    @Override
    public List<EmployeeRankingModel> getEmployeeRanking(Long restaurantId, Long ownerId) {
        validateOwner(restaurantId, ownerId);

        Map<Long, List<OrderEfficiencyModel>> ordersByEmployee = calculateOrdersEfficiency(restaurantId).stream()
                .filter(order -> order.getEmployeeId() != null)
                .collect(Collectors.groupingBy(OrderEfficiencyModel::getEmployeeId));

        List<EmployeeRankingModel> ranking = ordersByEmployee.entrySet().stream()
                .map(entry -> new EmployeeRankingModel(null, entry.getKey(),
                        averageSeconds(entry.getValue()), (long) entry.getValue().size()))
                .sorted(Comparator.comparing(EmployeeRankingModel::getAverageSeconds)
                        .thenComparing(EmployeeRankingModel::getEmployeeId))
                .toList();

        for (int i = 0; i < ranking.size(); i++) {
            ranking.get(i).setPosition(i + 1);
        }
        return ranking;
    }

    private void validateOwner(Long restaurantId, Long ownerId) {
        Long restaurantOwnerId = restaurantClientPort.getRestaurantOwnerId(restaurantId);

        if (!ownerId.equals(restaurantOwnerId)) {
            throw new NotRestaurantOwnerException(NOT_RESTAURANT_OWNER_MESSAGE);
        }
    }

    private List<OrderEfficiencyModel> calculateOrdersEfficiency(Long restaurantId) {
        Map<Long, List<TraceabilityModel>> logsByOrder = traceabilityPersistencePort
                .findByRestaurantId(restaurantId).stream()
                .collect(Collectors.groupingBy(TraceabilityModel::getOrderId));

        List<OrderEfficiencyModel> orders = new ArrayList<>();

        for (Map.Entry<Long, List<TraceabilityModel>> entry : logsByOrder.entrySet()) {
            Optional<TraceabilityModel> start = findLog(entry.getValue(), STATUS_PENDING);
            Optional<TraceabilityModel> end = findLog(entry.getValue(), STATUS_DELIVERED);

            if (start.isPresent() && end.isPresent()) {
                orders.add(toOrderEfficiency(entry.getKey(), start.get(), end.get()));
            }
        }

        orders.sort(Comparator.comparing(OrderEfficiencyModel::getOrderId));
        return orders;
    }

    private Optional<TraceabilityModel> findLog(List<TraceabilityModel> logs, String status) {
        return logs.stream()
                .filter(log -> status.equals(log.getNewStatus()))
                .filter(log -> log.getDate() != null)
                .min(Comparator.comparing(TraceabilityModel::getDate));
    }

    private OrderEfficiencyModel toOrderEfficiency(Long orderId, TraceabilityModel start, TraceabilityModel end) {
        long seconds = Math.max(0, Duration.between(start.getDate(), end.getDate()).getSeconds());
        return new OrderEfficiencyModel(orderId, end.getEmployeeId(), start.getDate(), end.getDate(), seconds);
    }

    private Long averageSeconds(List<OrderEfficiencyModel> orders) {
        double average = orders.stream()
                .map(OrderEfficiencyModel::getDurationSeconds)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);
        return Math.round(average);
    }
}
