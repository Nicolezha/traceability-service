package com.pragma.powerup.domain.validation;

import com.pragma.powerup.domain.exception.InvalidTraceabilityDataException;
import com.pragma.powerup.domain.model.TraceabilityModel;

import static com.pragma.powerup.domain.util.TraceabilityConstants.*;

public class TraceabilityValidator {

    public void validate(TraceabilityModel traceability) {
        if (traceability == null) {
            throw new
                    InvalidTraceabilityDataException(TRACEABILITY_DATA_REQUIRED_MESSAGE);
        }
        if (traceability.getOrderId() == null ||
                traceability.getOrderId() <= 0) {
            throw new
                    InvalidTraceabilityDataException(ORDER_ID_REQUIRED_MESSAGE);
        }
        if (traceability.getClientId() == null ||
                traceability.getClientId() <= 0) {
            throw new
                    InvalidTraceabilityDataException(CLIENT_ID_REQUIRED_MESSAGE);
        }
        if (traceability.getRestaurantId() == null ||
                traceability.getRestaurantId() <= 0) {
            throw new
                    InvalidTraceabilityDataException(RESTAURANT_ID_REQUIRED_MESSAGE);
        }
        if (traceability.getNewStatus() == null ||
                traceability.getNewStatus().isBlank()) {
            throw new
                    InvalidTraceabilityDataException(NEW_STATUS_REQUIRED_MESSAGE);
        }
    }
}
