package com.pragma.powerup.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeRankingModel {
    private Integer position;
    private Long employeeId;
    private Long averageSeconds;
    private Long ordersCount;
}
