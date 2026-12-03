package com.pragma.powerup.infrastructure.configuration;

import com.pragma.powerup.domain.api.ITraceabilityServicePort;
import com.pragma.powerup.domain.spi.ITraceabilityPersistencePort;
import com.pragma.powerup.domain.usecase.TraceabilityUseCase;
import com.pragma.powerup.domain.validation.TraceabilityValidator;
import com.pragma.powerup.infrastructure.out.dynamodb.adapter.TraceabilityDynamoDbAdapter;
import com.pragma.powerup.infrastructure.out.dynamodb.entity.TraceabilityEntity;
import com.pragma.powerup.infrastructure.out.dynamodb.mapper.ITraceabilityEntityMapper;
import com.pragma.powerup.domain.api.ITraceabilityEfficiencyServicePort;
import com.pragma.powerup.domain.spi.IRestaurantClientPort;
import com.pragma.powerup.domain.usecase.TraceabilityEfficiencyUseCase;
import com.pragma.powerup.infrastructure.out.feign.IPlazaFeignClient;
import com.pragma.powerup.infrastructure.out.feign.adapter.PlazaFeignAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.EnvironmentVariableCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.time.Clock;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    private final ITraceabilityEntityMapper traceabilityEntityMapper;
    private final IPlazaFeignClient plazaFeignClient;

    @Bean
    public DynamoDbClient
    dynamoDbClient(@Value("${aws.region}") String region) {
        return DynamoDbClient.builder()
                .region(Region.of(region))
                .credentialsProvider(EnvironmentVariableCredentialsProvider.create())
                .build();
    }

    @Bean
    public DynamoDbEnhancedClient
    dynamoDbEnhancedClient(DynamoDbClient dynamoDbClient) {
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }

    @Bean
    public DynamoDbTable<TraceabilityEntity> traceabilityTable(DynamoDbEnhancedClient enhancedClient,
                                                               @Value("${aws.dynamodb.table-name}") String tableName){

        return enhancedClient.table(tableName, TableSchema.fromBean(TraceabilityEntity.class));
    }

    @Bean
    public ITraceabilityPersistencePort traceabilityPersistencePort(DynamoDbTable<TraceabilityEntity> traceabilityTable) {

        return new TraceabilityDynamoDbAdapter(traceabilityTable, traceabilityEntityMapper);
    }

    @Bean
    public TraceabilityValidator traceabilityValidator() {
        return new TraceabilityValidator();
    }

    @Bean
    public ITraceabilityServicePort traceabilityServicePort(
            ITraceabilityPersistencePort traceabilityPersistencePort,
            TraceabilityValidator traceabilityValidator) {
        return new TraceabilityUseCase(traceabilityPersistencePort, traceabilityValidator, clock());
    }

    @Bean
    public Clock clock(){
        return Clock.systemDefaultZone();
    }

    @Bean
    public IRestaurantClientPort restaurantClientPort() {
        return new PlazaFeignAdapter(plazaFeignClient);
    }

    @Bean
    public ITraceabilityEfficiencyServicePort traceabilityEfficiencyServicePort(
            ITraceabilityPersistencePort traceabilityPersistencePort,
            IRestaurantClientPort restaurantClientPort) {
        return new TraceabilityEfficiencyUseCase(traceabilityPersistencePort, restaurantClientPort);
    }
}
