package com.pragma.powerup.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderEfficiencyModel {
    private Long orderId;
    private Long employeeId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Long durationSeconds;
}
