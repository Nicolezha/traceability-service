package com.pragma.powerup.domain.spi;

import com.pragma.powerup.domain.model.TraceabilityModel;
import java.util.List;

public interface ITraceabilityPersistencePort {

    void saveTraceability(TraceabilityModel traceabilityModel);

    List<TraceabilityModel> findByOrderId(Long orderId);

    List<TraceabilityModel> findByRestaurantId(Long restaurantId);
}