package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.response.EmployeeRankingResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.handler.ITraceabilityEfficiencyHandler;
import com.pragma.powerup.application.mapper.ITraceabilityEfficiencyResponseMapper;
import com.pragma.powerup.domain.api.ITraceabilityEfficiencyServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TraceabilityEfficiencyHandler implements ITraceabilityEfficiencyHandler {

    private final ITraceabilityEfficiencyServicePort traceabilityEfficiencyServicePort;
    private final ITraceabilityEfficiencyResponseMapper traceabilityEfficiencyResponseMapper;

    @Override
    public List<OrderEfficiencyResponseDto> getOrdersEfficiency(Long restaurantId, Long ownerId) {
        return traceabilityEfficiencyResponseMapper.toOrderEfficiencyResponseList(
                traceabilityEfficiencyServicePort.getOrdersEfficiency(restaurantId, ownerId));
    }

    @Override
    public List<EmployeeRankingResponseDto> getEmployeeRanking(Long restaurantId, Long ownerId) {
        return traceabilityEfficiencyResponseMapper.toEmployeeRankingResponseList(
                traceabilityEfficiencyServicePort.getEmployeeRanking(restaurantId, ownerId));
    }
}
