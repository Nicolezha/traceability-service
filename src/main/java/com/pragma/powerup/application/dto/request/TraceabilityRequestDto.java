package com.pragma.powerup.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TraceabilityRequestDto {

    @NotNull(message = "Order ID is required")
    @Positive(message = "Order ID must be greater than 0")
    private Long orderId;

    @NotNull(message = "Client ID is required")
    @Positive(message = "Client ID must be greater than 0")
    private Long clientId;

    @NotNull(message = "Restaurant ID is required")
    @Positive(message = "Restaurant ID must be greater than 0")
    private Long restaurantId;

    private Long employeeId;

    private String previousStatus;

    @NotBlank(message = "New status is required")
    private String newStatus;
}
