package com.pragma.powerup.domain.api;

import com.pragma.powerup.domain.model.EmployeeRankingModel;
import com.pragma.powerup.domain.model.OrderEfficiencyModel;

import java.util.List;

public interface ITraceabilityEfficiencyServicePort {

    List<OrderEfficiencyModel> getOrdersEfficiency(Long restaurantId, Long ownerId);

    List<EmployeeRankingModel> getEmployeeRanking(Long restaurantId, Long ownerId);
}
