package com.pragma.powerup.application.handler.impl;

import com.pragma.powerup.application.dto.request.TraceabilityRequestDto;
import com.pragma.powerup.application.dto.response.TraceabilityResponseDto;
import com.pragma.powerup.application.mapper.ITraceabilityRequestMapper;
import com.pragma.powerup.application.mapper.ITraceabilityResponseMapper;
import com.pragma.powerup.domain.api.ITraceabilityServicePort;
import com.pragma.powerup.domain.model.TraceabilityModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceabilityHandlerTest {

    @Mock
    private ITraceabilityServicePort traceabilityServicePort;

    @Mock
    private ITraceabilityRequestMapper traceabilityRequestMapper;

    @Mock
    private ITraceabilityResponseMapper traceabilityResponseMapper;

    @InjectMocks
    private TraceabilityHandler traceabilityHandler;

    @Test
    void saveTraceabilityShouldMapTheRequestAndDelegateToTheServicePort() {
        TraceabilityRequestDto request = new TraceabilityRequestDto();
        TraceabilityModel model = new TraceabilityModel();
        when(traceabilityRequestMapper.toTraceability(request)).thenReturn(model);

        traceabilityHandler.saveTraceability(request);

        verify(traceabilityServicePort).saveTraceability(model);
    }

    @Test
    void getOrderTraceabilityShouldReturnTheMappedLogsOfTheOrder() {
        List<TraceabilityModel> models = List.of(new TraceabilityModel());
        List<TraceabilityResponseDto> responses = List.of(new TraceabilityResponseDto());
        when(traceabilityServicePort.getOrderTraceability(100L, 7L)).thenReturn(models);
        when(traceabilityResponseMapper.toResponseList(models)).thenReturn(responses);

        List<TraceabilityResponseDto> result = traceabilityHandler.getOrderTraceability(100L, 7L);

        assertSame(responses, result);
    }
}
