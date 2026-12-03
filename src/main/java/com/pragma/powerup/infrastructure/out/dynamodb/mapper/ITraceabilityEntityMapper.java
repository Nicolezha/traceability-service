package com.pragma.powerup.infrastructure.out.dynamodb.mapper;

import com.pragma.powerup.domain.model.TraceabilityModel;
import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceabilityEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITraceabilityEntityMapper {

    TraceabilityEntity toEntity(TraceabilityModel traceabilityModel);

    TraceabilityModel toModel(TraceabilityEntity traceabilityEntity);
}
