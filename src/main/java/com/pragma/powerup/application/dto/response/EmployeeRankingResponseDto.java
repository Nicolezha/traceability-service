package com.pragma.powerup.application.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeRankingResponseDto {
    private Integer position;
    private Long employeeId;
    private Long averageSeconds;
    private Long ordersCount;
}
