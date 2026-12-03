package com.pragma.powerup.infrastructure.out.dynamodb.adapter;

import com.pragma.powerup.domain.exception.TraceabilityPersistenceException;
import com.pragma.powerup.domain.model.TraceabilityModel;
import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceabilityEntity;
import com.pragma.powerup.infrastructure.out.dynamodb.mapper.ITraceabilityEntityMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.pagination.sync.SdkIterable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.util.List;

import static com.pragma.powerup.domain.util.TraceabilityConstants.TRACEABILITY_PERSISTENCE_ERROR_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceabilityDynamoDbAdapterTest {

    private static final Long ORDER_ID = 100L;

    @Mock
    private DynamoDbTable<TraceabilityEntity> traceabilityTable;

    @Mock
    private ITraceabilityEntityMapper traceabilityEntityMapper;

    @Mock
    private PageIterable<TraceabilityEntity> pageIterable;

    @InjectMocks
    private TraceabilityDynamoDbAdapter traceabilityDynamoDbAdapter;

    @Test
    void saveTraceabilityShouldMapTheModelAndPutItInTheTable() {
        TraceabilityModel model = new TraceabilityModel();
        TraceabilityEntity entity = new TraceabilityEntity();
        when(traceabilityEntityMapper.toEntity(model)).thenReturn(entity);

        traceabilityDynamoDbAdapter.saveTraceability(model);

        verify(traceabilityTable).putItem(entity);
    }

    @Test
    void saveTraceabilityShouldThrowPersistenceExceptionWhenDynamoDbFails() {
        TraceabilityModel model = new TraceabilityModel();
        TraceabilityEntity entity = new TraceabilityEntity();
        when(traceabilityEntityMapper.toEntity(model)).thenReturn(entity);
        doThrow(DynamoDbException.builder().message("boom").build())
                .when(traceabilityTable).putItem(entity);

        TraceabilityPersistenceException ex = assertThrows(TraceabilityPersistenceException.class,
                () -> traceabilityDynamoDbAdapter.saveTraceability(model));

        assertEquals(TRACEABILITY_PERSISTENCE_ERROR_MESSAGE, ex.getMessage());
    }

    @Test
    void saveTraceabilityShouldThrowPersistenceExceptionWhenThereIsNoConnection() {
        TraceabilityModel model = new TraceabilityModel();
        TraceabilityEntity entity = new TraceabilityEntity();
        when(traceabilityEntityMapper.toEntity(model)).thenReturn(entity);
        doThrow(SdkClientException.create("no credentials"))
                .when(traceabilityTable).putItem(entity);

        TraceabilityPersistenceException ex = assertThrows(TraceabilityPersistenceException.class,
                () -> traceabilityDynamoDbAdapter.saveTraceability(model));

        assertEquals(TRACEABILITY_PERSISTENCE_ERROR_MESSAGE, ex.getMessage());
    }

    @Test
    void findByOrderIdShouldReturnTheMappedItemsInOrder() {
        TraceabilityEntity firstEntity = new TraceabilityEntity();
        TraceabilityEntity secondEntity = new TraceabilityEntity();
        TraceabilityModel firstModel = new TraceabilityModel();
        TraceabilityModel secondModel = new TraceabilityModel();
        List<TraceabilityEntity> entities = List.of(firstEntity, secondEntity);
        SdkIterable<TraceabilityEntity> items = entities::iterator;
        when(traceabilityTable.query(any(QueryConditional.class))).thenReturn(pageIterable);
        when(pageIterable.items()).thenReturn(items);
        when(traceabilityEntityMapper.toModel(firstEntity)).thenReturn(firstModel);
        when(traceabilityEntityMapper.toModel(secondEntity)).thenReturn(secondModel);

        List<TraceabilityModel> result = traceabilityDynamoDbAdapter.findByOrderId(ORDER_ID);

        assertEquals(2, result.size());
        assertSame(firstModel, result.get(0));
        assertSame(secondModel, result.get(1));
    }

    @Test
    void findByOrderIdShouldReturnAnEmptyListWhenThereAreNoItems() {
        SdkIterable<TraceabilityEntity> items = List.<TraceabilityEntity>of()::iterator;
        when(traceabilityTable.query(any(QueryConditional.class))).thenReturn(pageIterable);
        when(pageIterable.items()).thenReturn(items);

        List<TraceabilityModel> result = traceabilityDynamoDbAdapter.findByOrderId(ORDER_ID);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByOrderIdShouldThrowPersistenceExceptionWhenDynamoDbFails() {
        when(traceabilityTable.query(any(QueryConditional.class)))
                .thenThrow(DynamoDbException.builder().message("boom").build());

        TraceabilityPersistenceException ex = assertThrows(TraceabilityPersistenceException.class,
                () -> traceabilityDynamoDbAdapter.findByOrderId(ORDER_ID));

        assertEquals(TRACEABILITY_PERSISTENCE_ERROR_MESSAGE, ex.getMessage());
    }
}
