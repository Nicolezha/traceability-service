package com.pragma.powerup.domain.validation;

import com.pragma.powerup.domain.exception.InvalidTraceabilityDataException;
import com.pragma.powerup.domain.model.TraceabilityModel;
import org.junit.jupiter.api.Test;

import static com.pragma.powerup.domain.util.TraceabilityConstants.CLIENT_ID_REQUIRED_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.NEW_STATUS_REQUIRED_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.ORDER_ID_REQUIRED_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.RESTAURANT_ID_REQUIRED_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.TRACEABILITY_DATA_REQUIRED_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TraceabilityValidatorTest {

    private final TraceabilityValidator validator = new TraceabilityValidator();

    private TraceabilityModel validModel() {
        TraceabilityModel model = new TraceabilityModel();
        model.setOrderId(100L);
        model.setClientId(7L);
        model.setRestaurantId(10L);
        model.setNewStatus("PENDING");
        return model;
    }

    private void assertInvalid(TraceabilityModel model, String expectedMessage) {
        InvalidTraceabilityDataException ex = assertThrows(InvalidTraceabilityDataException.class,
                () -> validator.validate(model));
        assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    void validateShouldAcceptAValidModelWithoutEmployeeNorPreviousStatus() {
        assertDoesNotThrow(() -> validator.validate(validModel()));
    }

    @Test
    void validateShouldThrowWhenModelIsNull() {
        assertInvalid(null, TRACEABILITY_DATA_REQUIRED_MESSAGE);
    }

    @Test
    void validateShouldThrowWhenOrderIdIsNull() {
        TraceabilityModel model = validModel();
        model.setOrderId(null);
        assertInvalid(model, ORDER_ID_REQUIRED_MESSAGE);
    }

    @Test
    void validateShouldThrowWhenOrderIdIsNotPositive() {
        TraceabilityModel model = validModel();
        model.setOrderId(0L);
        assertInvalid(model, ORDER_ID_REQUIRED_MESSAGE);
    }

    @Test
    void validateShouldThrowWhenClientIdIsNull() {
        TraceabilityModel model = validModel();
        model.setClientId(null);
        assertInvalid(model, CLIENT_ID_REQUIRED_MESSAGE);
    }

    @Test
    void validateShouldThrowWhenClientIdIsNotPositive() {
        TraceabilityModel model = validModel();
        model.setClientId(-1L);
        assertInvalid(model, CLIENT_ID_REQUIRED_MESSAGE);
    }

    @Test
    void validateShouldThrowWhenRestaurantIdIsNull() {
        TraceabilityModel model = validModel();
        model.setRestaurantId(null);
        assertInvalid(model, RESTAURANT_ID_REQUIRED_MESSAGE);
    }

    @Test
    void validateShouldThrowWhenRestaurantIdIsNotPositive() {
        TraceabilityModel model = validModel();
        model.setRestaurantId(0L);
        assertInvalid(model, RESTAURANT_ID_REQUIRED_MESSAGE);
    }

    @Test
    void validateShouldThrowWhenNewStatusIsNull() {
        TraceabilityModel model = validModel();
        model.setNewStatus(null);
        assertInvalid(model, NEW_STATUS_REQUIRED_MESSAGE);
    }

    @Test
    void validateShouldThrowWhenNewStatusIsBlank() {
        TraceabilityModel model = validModel();
        model.setNewStatus("   ");
        assertInvalid(model, NEW_STATUS_REQUIRED_MESSAGE);
    }
}
