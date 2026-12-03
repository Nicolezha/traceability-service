package com.pragma.powerup.infrastructure.out.dynamodb.adapter;

import com.pragma.powerup.domain.exception.TraceabilityPersistenceException;
import com.pragma.powerup.domain.model.TraceabilityModel;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceabilityEntity;
import com.pragma.powerup.infrastructure.out.dynamodb.mapper.ITraceabilityEntityMapper;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;

import static com.pragma.powerup.domain.util.TraceabilityConstants.TRACEABILITY_PERSISTENCE_ERROR_MESSAGE;

@RequiredArgsConstructor
public class TraceabilityDynamoDbAdapter implements ITraceabilityPersistencePort {

    private static final String RESTAURANT_INDEX_NAME = "restaurantId-index";

    private final DynamoDbTable<TraceabilityEntity> traceabilityTable;
    private final ITraceabilityEntityMapper traceabilityEntityMapper;

    @Override
    public void saveTraceability(TraceabilityModel traceabilityModel) {
        try {
            traceabilityTable.putItem(traceabilityEntityMapper.toEntity(traceabilityModel));
        } catch (SdkException e) {
            throw new TraceabilityPersistenceException(TRACEABILITY_PERSISTENCE_ERROR_MESSAGE);
        }
    }

    @Override
    public List<TraceabilityModel> findByOrderId(Long orderId) {
        try {
            QueryConditional condition = QueryConditional.keyEqualTo(Key.builder()
                    .partitionValue(orderId).build());

            return traceabilityTable.query(condition)
                    .items()
                    .stream()
                    .map(traceabilityEntityMapper::toModel)
                    .toList();
        } catch (SdkException e) {
            throw new TraceabilityPersistenceException(TRACEABILITY_PERSISTENCE_ERROR_MESSAGE);
        }
    }

    @Override
    public List<TraceabilityModel> findByRestaurantId(Long restaurantId) {
        try {
            DynamoDbIndex<TraceabilityEntity> restaurantIndex = traceabilityTable.index(RESTAURANT_INDEX_NAME);
            QueryConditional condition = QueryConditional.keyEqualTo(Key.builder()
                    .partitionValue(restaurantId).build());

            return restaurantIndex.query(condition)
                    .stream()
                    .flatMap(page -> page.items().stream())
                    .map(traceabilityEntityMapper::toModel)
                    .toList();
        } catch (SdkException e) {
            throw new TraceabilityPersistenceException(TRACEABILITY_PERSISTENCE_ERROR_MESSAGE);
        }
    }
}
