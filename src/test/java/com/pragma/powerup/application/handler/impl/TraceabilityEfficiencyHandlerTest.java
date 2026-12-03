package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.response.EmployeeRankingResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.mapper.ITraceabilityEfficiencyResponseMapper;
import com.pragma.powerup.domain.api.ITraceabilityEfficiencyServicePort;
import com.pragma.powerup.domain.model.EmployeeRankingModel;
import com.pragma.powerup.domain.model.OrderEfficiencyModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceabilityEfficiencyHandlerTest {

    @Mock
    private ITraceabilityEfficiencyServicePort traceabilityEfficiencyServicePort;

    @Mock
    private ITraceabilityEfficiencyResponseMapper traceabilityEfficiencyResponseMapper;

    @InjectMocks
    private TraceabilityEfficiencyHandler traceabilityEfficiencyHandler;

    @Test
    void getOrdersEfficiencyShouldReturnTheMappedOrders() {
        List<OrderEfficiencyModel> models = List.of(new OrderEfficiencyModel());
        List<OrderEfficiencyResponseDto> responses = List.of(new OrderEfficiencyResponseDto());
        when(traceabilityEfficiencyServicePort.getOrdersEfficiency(10L, 1L)).thenReturn(models);
        when(traceabilityEfficiencyResponseMapper.toOrderEfficiencyResponseList(models)).thenReturn(responses);

        assertSame(responses, traceabilityEfficiencyHandler.getOrdersEfficiency(10L, 1L));
    }

    @Test
    void getEmployeeRankingShouldReturnTheMappedRanking() {
        List<EmployeeRankingModel> models = List.of(new EmployeeRankingModel());
        List<EmployeeRankingResponseDto> responses = List.of(new EmployeeRankingResponseDto());
        when(traceabilityEfficiencyServicePort.getEmployeeRanking(10L, 1L)).thenReturn(models);
        when(traceabilityEfficiencyResponseMapper.toEmployeeRankingResponseList(models)).thenReturn(responses);

        assertSame(responses, traceabilityEfficiencyHandler.getEmployeeRanking(10L, 1L));
    }
}
