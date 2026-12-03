package com.pragma.powerup.domain.usecase;

import com.pragma.powerup.domain.api.ITraceabilityServicePort;
import com.pragma.powerup.domain.exception.OrderNotFromClientException;
import com.pragma.powerup.domain.exception.TraceabilityNotFoundException;
import com.pragma.powerup.domain.model.TraceabilityModel;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import com.pragma.powerup.domain.validation.TraceabilityValidator;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import static com.pragma.powerup.domain.util.TraceabilityConstants.ORDER_NOT_FROM_CLIENT_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.TRACEABILITY_NOT_FOUND_MESSAGE;

public class TraceabilityUseCase implements ITraceabilityServicePort {

    private final ITraceabilityPersistencePort traceabilityPersistencePort;
    private final TraceabilityValidator traceabilityValidator;
    private final Clock clock;

    public TraceabilityUseCase(ITraceabilityPersistencePort traceabilityPersistencePort, TraceabilityValidator traceabilityValidator, Clock clock) {
        this.traceabilityPersistencePort = traceabilityPersistencePort;
        this.traceabilityValidator = traceabilityValidator;
        this.clock = clock;
    }

    @Override
    public void saveTraceability(TraceabilityModel traceabilityModel) {
        traceabilityValidator.validate(traceabilityModel);

        if(traceabilityModel.getDate() == null){
            traceabilityModel.setDate(LocalDateTime.now(clock));
        }

        traceabilityPersistencePort.saveTraceability(traceabilityModel);
    }

    @Override
    public List<TraceabilityModel> getOrderTraceability(Long orderId, Long authenticatedClientId) {

        List<TraceabilityModel> logs = traceabilityPersistencePort.findByOrderId(orderId);

        if(logs.isEmpty()){
            throw new TraceabilityNotFoundException(TRACEABILITY_NOT_FOUND_MESSAGE);
        }

        if(!authenticatedClientId.equals(logs.get(0).getClientId())){
            throw new OrderNotFromClientException(ORDER_NOT_FROM_CLIENT_MESSAGE);
        }

        return logs;
    }
}