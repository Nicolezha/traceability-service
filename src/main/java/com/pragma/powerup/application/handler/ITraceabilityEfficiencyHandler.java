package com.pragma.powerup.application.handler;

import com.pragma.powerup.application.dto.response.EmployeeRankingResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;

import java.util.List;

public interface ITraceabilityEfficiencyHandler {

    List<OrderEfficiencyResponseDto> getOrdersEfficiency(Long restaurantId, Long ownerId);

    List<EmployeeRankingResponseDto> getEmployeeRanking(Long restaurantId, Long ownerId);
}
