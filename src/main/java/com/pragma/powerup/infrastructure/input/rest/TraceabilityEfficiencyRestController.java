package com.pragma.powerup.infrastructure.input.rest;

import com.pragma.powerup.application.dto.response.EmployeeRankingResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.application.handler.ITraceabilityEfficiencyHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/traceability/restaurant/{restaurantId}/efficiency")
@RequiredArgsConstructor
public class TraceabilityEfficiencyRestController {

    private final ITraceabilityEfficiencyHandler traceabilityEfficiencyHandler;

    @Operation(summary = "Time each delivered order took, from creation to delivery",
            description = "Only orders already DELIVERED are included. Durations are in seconds.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Efficiency of each delivered order"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content),
            @ApiResponse(responseCode = "403", description = "Only the owner of the restaurant can view it", content = @Content),
            @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content),
            @ApiResponse(responseCode = "503", description = "Plaza service or traceability storage unavailable", content = @Content)
    })
    @GetMapping("/orders")
    public ResponseEntity<List<OrderEfficiencyResponseDto>> getOrdersEfficiency(
            @PathVariable Long restaurantId, Authentication authentication) {
        Long ownerId = (Long) authentication.getDetails();
        return ResponseEntity.ok(traceabilityEfficiencyHandler.getOrdersEfficiency(restaurantId, ownerId));
    }

    @Operation(summary = "Ranking of employees by average time per delivered order",
            description = "Fastest employee first. Averages are in seconds.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee ranking"),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token", content = @Content),
            @ApiResponse(responseCode = "403", description = "Only the owner of the restaurant can view it", content = @Content),
            @ApiResponse(responseCode = "404", description = "Restaurant not found", content = @Content),
            @ApiResponse(responseCode = "503", description = "Plaza service or traceability storage unavailable", content = @Content)
    })
    @GetMapping("/employees")
    public ResponseEntity<List<EmployeeRankingResponseDto>> getEmployeeRanking(
            @PathVariable Long restaurantId, Authentication authentication) {
        Long ownerId = (Long) authentication.getDetails();
        return ResponseEntity.ok(traceabilityEfficiencyHandler.getEmployeeRanking(restaurantId, ownerId));
    }
}
