package com.pragma.powerup.application.mapper;

import com.pragma.powerup.application.dto.response.EmployeeRankingResponseDto;
import com.pragma.powerup.application.dto.response.OrderEfficiencyResponseDto;
import com.pragma.powerup.domain.model.EmployeeRankingModel;
import com.pragma.powerup.domain.model.OrderEfficiencyModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITraceabilityEfficiencyResponseMapper {

    List<OrderEfficiencyResponseDto> toOrderEfficiencyResponseList(List<OrderEfficiencyModel> orders);

    List<EmployeeRankingResponseDto> toEmployeeRankingResponseList(List<EmployeeRankingModel> ranking);
}
